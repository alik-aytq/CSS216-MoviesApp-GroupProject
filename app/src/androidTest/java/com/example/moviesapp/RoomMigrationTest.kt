package com.example.moviesapp

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.moviesapp.data.local.MovieEntity
import com.example.moviesapp.data.local.MovieWatchStatusEntity
import com.example.moviesapp.data.local.MoviesDatabase
import com.example.moviesapp.data.local.SavedMovieEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomMigrationTest {

    private val context: Context
        get() = InstrumentationRegistry
            .getInstrumentation().targetContext

    @Test
    fun migrationPreservesFavoritesAndNotes() = runBlocking {
        val name = "migration_test.db"
        context.deleteDatabase(name)

        val oldDb = context.openOrCreateDatabase(
            name, Context.MODE_PRIVATE, null
        )

        oldDb.execSQL(
            """
            CREATE TABLE saved_movies (
                id TEXT NOT NULL PRIMARY KEY,
                title TEXT NOT NULL,
                year INTEGER NOT NULL,
                genre TEXT NOT NULL,
                duration TEXT NOT NULL,
                rating REAL NOT NULL,
                description TEXT NOT NULL,
                posterUrl TEXT,
                note TEXT NOT NULL
            )
            """.trimIndent()
        )

        oldDb.execSQL(
            """
            INSERT INTO saved_movies
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """.trimIndent(),
            arrayOf(
                "550", "Fight Club", 1999,
                "Movie", "—", 8.4,
                "Test overview", null, "Watch again"
            )
        )

        oldDb.version = 1
        oldDb.close()

        val database = Room.databaseBuilder(
            context,
            MoviesDatabase::class.java,
            name
        )
            .addMigrations(
                MoviesDatabase.MIGRATION_1_2,
                MoviesDatabase.MIGRATION_2_3
            )
            .build()

        try {
            val favorites = database
                .savedMovieDao().observeAll().first()

            assertEquals(1, favorites.size)
            assertEquals("550", favorites.first().id)
            assertEquals(
                "Watch again",
                favorites.first().note
            )

            assertTrue(
                database.watchStatusDao()
                    .observeAll().first().isEmpty()
            )
        } finally {
            database.close()
            context.deleteDatabase(name)
        }
    }

    @Test
    fun updatingMovieKeepsNoteAndWatchStatus() = runBlocking {
        val database = Room.inMemoryDatabaseBuilder(
            context,
            MoviesDatabase::class.java
        ).build()

        try {
            val movie = MovieEntity(
                id = "550",
                title = "Fight Club",
                year = 1999,
                genre = "Drama",
                duration = "139 min",
                rating = 8.4,
                description = "Test",
                posterUrl = null
            )

            database.movieDao().upsert(movie)

            database.savedMovieDao().insert(
                SavedMovieEntity(
                    movieId = "550",
                    note = "Watch again"
                )
            )

            database.watchStatusDao().upsert(
                MovieWatchStatusEntity(
                    movieId = "550",
                    status = "WATCHED",
                    updatedAt = 1L
                )
            )

            database.movieDao().upsert(
                movie.copy(rating = 9.0)
            )

            val favorite = database.savedMovieDao()
                .observeAll().first().single()

            val status = database.watchStatusDao()
                .observeAll().first().single()

            assertEquals(9.0, favorite.rating, 0.0)
            assertEquals("Watch again", favorite.note)
            assertEquals("WATCHED", status.status)
        } finally {
            database.close()
        }
    }
}
