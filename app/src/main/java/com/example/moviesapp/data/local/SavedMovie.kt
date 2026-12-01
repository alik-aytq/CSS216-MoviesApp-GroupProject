package com.example.moviesapp.data.local

data class SavedMovie(
    val id: String,
    val title: String,
    val year: Int,
    val genre: String,
    val duration: String,
    val rating: Double,
    val description: String,
    val posterUrl: String?,
    val note: String = ""
)