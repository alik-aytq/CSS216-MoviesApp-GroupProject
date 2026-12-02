package com.example.moviesapp.ui.screens.watch

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.moviesapp.ui.components.MovieCard
import com.example.moviesapp.ui.model.MovieUiModel

@Composable
fun WatchStatusScreen(
    title: String,
    movies: List<MovieUiModel>,
    favoriteIds: Set<String>,
    onMovieClick: (String) -> Unit,
    onFavoriteClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            title,
            style = MaterialTheme.typography.headlineMedium
        )

        if (movies.isEmpty()) {
            Text(
                "No movies in this list yet.",
                modifier = Modifier.padding(top = 16.dp)
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(
                    top = 16.dp,
                    bottom = 16.dp
                )
            ) {
                items(movies, key = { it.id }) { movie ->
                    MovieCard(
                        movie = movie,
                        isFavorite = movie.id in favoriteIds,
                        onOpen = {
                            onMovieClick(movie.id)
                        },
                        onToggleFavorite = {
                            onFavoriteClick(movie.id)
                        }
                    )
                }
            }
        }
    }
}
