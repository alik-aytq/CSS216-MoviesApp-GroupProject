package com.example.moviesapp.ui.state

import com.example.moviesapp.ui.model.MovieUiModel

sealed interface ApiStatus {
    data object Loading : ApiStatus
    data object Success : ApiStatus
    data object Empty : ApiStatus
    data object Offline : ApiStatus
    data class Error(
        val message: String
    ) : ApiStatus
}

data class MoviesUiState(
    val movies: List<MovieUiModel> = emptyList(),
    val favoriteIds: Set<String> = emptySet(),
    val searchText: String = "",
    val searchResults: List<MovieUiModel>? = null,
    val searchLoading: Boolean = false,
    val status: ApiStatus = ApiStatus.Loading
) {
    val filteredMovies: List<MovieUiModel>
        get() {
            if (searchText.isBlank()) return movies

            return (searchResults ?: movies).filter {
                it.title.contains(
                    searchText.trim(),
                    ignoreCase = true
                )
            }
        }
}
