package com.example.moviesapp.data.local

import androidx.room.withTransaction
import com.example.moviesapp.ui.model.MovieUiModel

class MovieWatchRepository(
    private val database: MoviesDatabase
) {
    val statuses = database.watchStatusDao().observeAll()

    suspend fun setStatus(
        movie: MovieUiModel,
        status: String?
    ) {
        require(
            status == null ||
                    status == "WATCHLIST" ||
                    status == "WATCHED"
        )

        database.withTransaction {
            database.movieDao().upsert(
                movie.toMovieEntity()
            )

            if (status == null) {
                database.watchStatusDao().delete(movie.id)
            } else {
                database.watchStatusDao().upsert(
                    MovieWatchStatusEntity(
                        movieId = movie.id,
                        status = status,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
        }
    }
}