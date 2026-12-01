package com.example.moviesapp.data.local

import androidx.room.withTransaction
import com.example.moviesapp.ui.model.MovieUiModel

class SavedMovieRepository(
    private val database: MoviesDatabase
) {
    private val dao = database.savedMovieDao()
    private val movieDao = database.movieDao()

    val saved = dao.observeAll()

    suspend fun add(movie: MovieUiModel) {
        database.withTransaction {
            movieDao.upsert(movie.toMovieEntity())

            dao.insert(
                SavedMovieEntity(
                    movieId = movie.id,
                    note = "",
                    savedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun updateNote(id: String, note: String) {
        dao.updateNote(id, note)
    }

    suspend fun delete(id: String) {
        dao.delete(id)
    }
}