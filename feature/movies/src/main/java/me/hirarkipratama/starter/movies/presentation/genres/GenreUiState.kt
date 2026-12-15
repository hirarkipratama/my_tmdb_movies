package me.hirarkipratama.starter.movies.presentation.genres

import me.hirarkipratama.starter.movies.domain.model.MovieGenre

sealed interface GenreUiState {
    data object Loading : GenreUiState
    data class Success(val genres: List<MovieGenre>) : GenreUiState
    data object Empty : GenreUiState
    data class Error(val exception: Exception) : GenreUiState
}
