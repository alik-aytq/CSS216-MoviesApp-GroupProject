package com.example.moviesapp.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "movie_watch_status",
    foreignKeys = [
        ForeignKey(
            entity = MovieEntity::class,
            parentColumns = ["id"],
            childColumns = ["movieId"],
            onDelete = ForeignKey.RESTRICT
        )
    ]
)
data class MovieWatchStatusEntity(
    @PrimaryKey val movieId: String,
    val status: String,
    val updatedAt: Long
)