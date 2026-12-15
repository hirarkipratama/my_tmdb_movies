package me.hirarkipratama.starter.movies.presentation.detail

import me.hirarkipratama.starter.movies.domain.model.MovieDetail
import me.hirarkipratama.starter.movies.domain.model.MovieVideo

sealed interface MovieDetailsUiState {
    data object Loading : MovieDetailsUiState
    data class Success(
        val detail: MovieDetail,
        val trailer: MovieVideo? = null,
        val trailerLoading: Boolean = false,
        val trailerError: String? = null,
    ) : MovieDetailsUiState
    data class Error(val message: String, val throwable: Throwable? = null) : MovieDetailsUiState
}
