package com.example.moviesapp.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        MovieEntity::class,
        SavedMovieEntity::class,
        MovieWatchStatusEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class MoviesDatabase : RoomDatabase() {

    abstract fun movieDao(): MovieDao
    abstract fun savedMovieDao(): SavedMovieDao
    abstract fun watchStatusDao(): MovieWatchStatusDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS movies (
                        id TEXT NOT NULL PRIMARY KEY,
                        title TEXT NOT NULL,
                        year INTEGER NOT NULL,
                        genre TEXT NOT NULL,
                        duration TEXT NOT NULL,
                        rating REAL NOT NULL,
                        description TEXT NOT NULL,
                        posterUrl TEXT,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO movies (
                        id, title, year, genre, duration,
                        rating, description, posterUrl, updatedAt
                    )
                    SELECT
                        id, title, year, genre, duration,
                        rating, description, posterUrl, 0
                    FROM saved_movies
                    """.trimIndent()
                )
                db.execSQL(
                    "ALTER TABLE saved_movies RENAME TO old_saved_movies"
                )
                db.execSQL(
                    """
                    CREATE TABLE saved_movies (
                        movieId TEXT NOT NULL PRIMARY KEY,
                        note TEXT NOT NULL,
                        savedAt INTEGER NOT NULL,
                        FOREIGN KEY(movieId)
                        REFERENCES movies(id)
                        ON UPDATE NO ACTION
                        ON DELETE RESTRICT
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    INSERT INTO saved_movies (movieId, note, savedAt)
                    SELECT id, note, 0
                    FROM old_saved_movies
                    """.trimIndent()
                )
                db.execSQL("DROP TABLE old_saved_movies")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
            CREATE TABLE IF NOT EXISTS movie_watch_status (
                movieId TEXT NOT NULL PRIMARY KEY,
                status TEXT NOT NULL,
                updatedAt INTEGER NOT NULL,
                FOREIGN KEY(movieId)
                REFERENCES movies(id)
                ON UPDATE NO ACTION
                ON DELETE RESTRICT
            )
            """.trimIndent()
                )
            }
        }
        @Volatile
        private var instance: MoviesDatabase? = null

        fun get(context: Context): MoviesDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    MoviesDatabase::class.java,
                    "movies.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3
                    )
                    .build()
                    .also { instance = it }
            }
    }
}