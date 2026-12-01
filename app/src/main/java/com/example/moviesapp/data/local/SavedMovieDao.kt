package com.example.moviesapp.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedMovieDao {

    @Query(
        """
        SELECT
            m.id AS id,
            m.title AS title,
            m.year AS year,
            m.genre AS genre,
            m.duration AS duration,
            m.rating AS rating,
            m.description AS description,
            m.posterUrl AS posterUrl,
            s.note AS note
        FROM saved_movies AS s
        INNER JOIN movies AS m ON m.id = s.movieId
        ORDER BY m.title
        """
    )
    fun observeAll(): Flow<List<SavedMovie>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(movie: SavedMovieEntity)

    @Query(
        "UPDATE saved_movies SET note = :note WHERE movieId = :id"
    )
    suspend fun updateNote(id: String, note: String)

    @Query("DELETE FROM saved_movies WHERE movieId = :id")
    suspend fun delete(id: String)
}