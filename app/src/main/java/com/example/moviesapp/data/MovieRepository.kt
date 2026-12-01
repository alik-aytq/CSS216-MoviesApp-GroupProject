package com.example.moviesapp.data

import androidx.compose.ui.graphics.Color
import com.example.moviesapp.data.remote.MovieDto
import com.example.moviesapp.data.remote.TmdbApi
import com.example.moviesapp.ui.model.MovieUiModel

class MovieRepository(
    private val api: TmdbApi
) {
    suspend fun getMovies(): List<MovieUiModel> {
        return api.popular().results.map { it.toModel() }
    }

    suspend fun searchMovies(
        query: String
    ): List<MovieUiModel> {
        return api.search(query).results.map { it.toModel() }
    }

    suspend fun getMovieDetails(id: String): MovieUiModel {
        val dto = api.details(id)

        return MovieUiModel(
            id = dto.id.toString(),
            title = dto.title,
            year = dto.releaseDate
                ?.take(4)
                ?.toIntOrNull() ?: 0,
            genre = dto.genres.joinToString(", ") {
                it.name
            }.ifBlank { "Movie" },
            duration = dto.runtime
                ?.takeIf { it > 0 }
                ?.let { "$it min" } ?: "—",
            rating = dto.voteAverage,
            description = dto.overview,
            posterColor = Color.DarkGray,
            posterUrl = dto.posterPath?.let {
                "https://image.tmdb.org/t/p/w500$it"
            }
        )
    }

    private fun MovieDto.toModel(): MovieUiModel {
        return MovieUiModel(
            id = id.toString(),
            title = title,
            year = releaseDate
                ?.take(4)
                ?.toIntOrNull() ?: 0,
            genre = "Movie",
            duration = "—",
            rating = voteAverage,
            description = overview,
            posterColor = Color.DarkGray,
            posterUrl = posterPath?.let {
                "https://image.tmdb.org/t/p/w500$it"
            }
        )
    }
}