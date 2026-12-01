package com.example.moviesapp.data.local

import org.junit.Assert.assertEquals
import org.junit.Test

class SavedMovieRepositoryTest {

    @Test
    fun savedMovieStoresNote() {
        val movie = SavedMovie(
            id = "550",
            title = "Fight Club",
            year = 1999,
            genre = "Movie",
            duration = "—",
            rating = 8.4,
            description = "Test",
            posterUrl = null,
            note = "Watch again"
        )

        assertEquals("550", movie.id)
        assertEquals("Watch again", movie.note)
    }
}