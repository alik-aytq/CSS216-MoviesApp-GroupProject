package com.example.moviesapp.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface MovieWatchStatusDao {

    @Query("SELECT * FROM movie_watch_status")
    fun observeAll(): Flow<List<MovieWatchStatusEntity>>

    @Upsert
    suspend fun upsert(status: MovieWatchStatusEntity)

    @Query(
        "DELETE FROM movie_watch_status WHERE movieId = :movieId"
    )
    suspend fun delete(movieId: String)
}