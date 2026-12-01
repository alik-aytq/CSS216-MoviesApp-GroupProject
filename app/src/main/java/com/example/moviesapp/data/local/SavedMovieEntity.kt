package com.example.moviesapp.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "saved_movies",
    foreignKeys = [
        ForeignKey(
            entity = MovieEntity::class,
            parentColumns = ["id"],
            childColumns = ["movieId"],
            onDelete = ForeignKey.RESTRICT
        )
    ]
)
data class SavedMovieEntity(
    @PrimaryKey val movieId: String,
    val note: String = "",
    val savedAt: Long = 0L
)