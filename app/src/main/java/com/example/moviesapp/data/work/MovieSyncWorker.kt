package com.example.moviesapp.data.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.moviesapp.BuildConfig
import com.example.moviesapp.data.MovieRepository
import com.example.moviesapp.data.local.MoviesDatabase
import com.example.moviesapp.data.local.toMovieEntity
import com.example.moviesapp.data.preferences.SyncPreferences
import com.example.moviesapp.data.remote.TmdbClient
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

class MovieSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        if (BuildConfig.TMDB_TOKEN.isBlank()) {
            return Result.failure()
        }

        return try {
            val repository = MovieRepository(TmdbClient.api)

            val movies = repository.getMovies()

            if (movies.isNotEmpty()) {
                val database = MoviesDatabase.get(
                    applicationContext
                )

                database.movieDao().upsertAll(
                    movies.map { it.toMovieEntity() }
                )

                SyncPreferences(applicationContext)
                    .setLastSyncedAt(
                        System.currentTimeMillis()
                    )
            }

            Result.success()

        } catch (cancel: CancellationException) {
            throw cancel

        } catch (_: IOException) {
            Result.retry()

        } catch (error: HttpException) {
            if (
                error.code() == 429 ||
                error.code() in 500..599
            ) {
                Result.retry()
            } else {
                Result.failure()
            }

        } catch (_: Exception) {
            Result.failure()
        }
    }
}