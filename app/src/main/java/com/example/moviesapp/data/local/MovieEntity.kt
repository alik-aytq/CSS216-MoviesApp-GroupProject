package com.example.moviesapp.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "movies")
data class MovieEntity(
    @PrimaryKey val id: String,
    val title: String,
    val year: Int,
    val genre: String,
    val duration: String,
    val rating: Double,
    val description: String,
    val posterUrl: String?,
    val updatedAt: Long = 0L
)