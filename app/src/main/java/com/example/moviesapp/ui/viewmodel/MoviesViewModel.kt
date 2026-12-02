package com.example.moviesapp.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.moviesapp.BuildConfig
import com.example.moviesapp.data.MovieRepository
import com.example.moviesapp.data.local.MoviesDatabase
import com.example.moviesapp.data.local.SavedMovie
import com.example.moviesapp.data.local.SavedMovieRepository
import com.example.moviesapp.data.preferences.ThemePreferences
import com.example.moviesapp.data.remote.TmdbClient
import com.example.moviesapp.ui.state.ApiStatus
import com.example.moviesapp.ui.state.MoviesUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.example.moviesapp.data.local.toMovieEntity
import com.example.moviesapp.data.local.MovieWatchRepository
import kotlinx.coroutines.flow.map
import com.example.moviesapp.data.local.toUiModel
import com.example.moviesapp.ui.model.MovieUiModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import com.example.moviesapp.data.preferences.SyncPreferences
import com.example.moviesapp.data.work.MovieSyncScheduler

class MoviesViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val remote = MovieRepository(TmdbClient.api)

    private val database = MoviesDatabase.get(application)

    private val local = SavedMovieRepository(database)

    private val preferences = ThemePreferences(application)

    private val syncPreferences = SyncPreferences(application)

    val lastSyncedAt: StateFlow<Long> =
        syncPreferences.lastSyncedAt.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0L
        )

    private val _uiState = MutableStateFlow(MoviesUiState())

    val uiState: StateFlow<MoviesUiState> =
        _uiState.asStateFlow()

    private val _movieDetails =
        MutableStateFlow<Map<String, MovieUiModel>>(emptyMap())

    val movieDetails: StateFlow<Map<String, MovieUiModel>> =
        _movieDetails.asStateFlow()

    private var searchJob: Job? = null

    private val watchRepository =
        MovieWatchRepository(database)

    val watchStatuses: StateFlow<Map<String, String>> =
        watchRepository.statuses.map { records ->
            records.associate {
                it.movieId to it.status
            }
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyMap()
        )

    val savedMovies: StateFlow<List<SavedMovie>> =
        local.saved.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val darkTheme: StateFlow<Boolean> =
        preferences.darkTheme.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            true
        )
    val sortByRating: StateFlow<Boolean> =
        preferences.sortByRating.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            false
        )

    init {
        MovieSyncScheduler.schedule(application)

        viewModelScope.launch {
            database.movieDao().observeAll().collect { cached ->
                _uiState.update { current ->
                    current.copy(
                        movies = cached.map { it.toUiModel() }
                    )
                }
            }
        }

        viewModelScope.launch {
            local.saved.collect { saved ->
                _uiState.update {
                    it.copy(
                        favoriteIds = saved.map { movie ->
                            movie.id
                        }.toSet()
                    )
                }
            }
        }

        retry()
    }

    fun retry() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(status = ApiStatus.Loading)
            }

            try {
                check(BuildConfig.TMDB_TOKEN.isNotBlank()) {
                    "Set TMDB_TOKEN in local.properties"
                }

                val movies = remote.getMovies()
                database.movieDao().upsertAll(
                    movies.map { it.toMovieEntity() }
                )

                _uiState.update {
                    it.copy(
                        movies = movies,
                        status = if (movies.isEmpty()) {
                            ApiStatus.Empty
                        } else {
                            ApiStatus.Success
                        }
                    )
                }
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                _uiState.update { current ->
                    current.copy(
                        status = if (current.movies.isNotEmpty()) {
                            ApiStatus.Offline
                        } else {
                            ApiStatus.Error(
                                error.localizedMessage ?: "Network error"
                            )
                        }
                    )
                }
            }
        }
    }

    fun setSortByRating(value: Boolean) {
        viewModelScope.launch {
            preferences.setSortByRating(value)
        }
    }

    fun toggleFavorite(movieId: String) {
        val selected = _uiState.value.movies
            .firstOrNull { it.id == movieId }

        viewModelScope.launch {
            if (movieId in _uiState.value.favoriteIds) {
                local.delete(movieId)
            } else if (selected != null) {
                local.add(selected)
            }
        }
    }

    fun deleteSaved(id: String) {
        viewModelScope.launch {
            local.delete(id)
        }
    }

    fun updateNote(id: String, note: String) {
        viewModelScope.launch {
            local.updateNote(id, note)
        }
    }

    fun updateSearchText(text: String) {
        searchJob?.cancel()

        _uiState.update {
            it.copy(
                searchText = text,
                searchResults = null,
                searchLoading = text.isNotBlank()
            )
        }

        if (text.isBlank()) return

        searchJob = viewModelScope.launch {
            delay(350)

            try {
                val result = remote.searchMovies(text.trim())

                database.movieDao().upsertAll(
                    result.map { it.toMovieEntity() }
                )

                _uiState.update { current ->
                    if (current.searchText == text) {
                        current.copy(
                            searchResults = result,
                            searchLoading = false
                        )
                    } else {
                        current
                    }
                }
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (error: Exception) {
                _uiState.update { current ->
                    if (current.searchText == text) {
                        current.copy(
                            searchResults = null,
                            searchLoading = false
                        )
                    } else {
                        current
                    }
                }
            }
        }
    }

    fun syncNow() {
        MovieSyncScheduler.syncNow(getApplication())
    }

    fun loadMovieDetails(id: String) {
        viewModelScope.launch {
            try {
                val movie = remote.getMovieDetails(id)

                database.movieDao().upsert(
                    movie.toMovieEntity()
                )

                _movieDetails.update {
                    it + (id to movie)
                }
            } catch (cancel: CancellationException) {
                throw cancel
            } catch (_: Exception) {
                // Если нет интернета, остаются кешированные данные.
            }
        }
    }

    fun setDarkTheme(value: Boolean) {
        viewModelScope.launch {
            preferences.setDarkTheme(value)
        }
    }

    fun setWatchStatus(
        movieId: String,
        status: String?
    ) {
        val movie =
            _uiState.value.movies.firstOrNull {
                it.id == movieId
            }
                ?: _uiState.value.searchResults
                    ?.firstOrNull { it.id == movieId }
                ?: _movieDetails.value[movieId]
                ?: savedMovies.value.firstOrNull {
                    it.id == movieId
                }?.toUiModel()
                ?: return

        viewModelScope.launch {
            watchRepository.setStatus(movie, status)
        }
    }
}
