package me.hirarkipratama.starter.movies.presentation.reviews

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import me.hirarkipratama.starter.movies.domain.usecase.GetMovieReviewsUseCase

class MovieReviewsViewModel(
    private val getReviewsUseCase: GetMovieReviewsUseCase,
    initialMovieId: Int = 0,
) : ViewModel() {
    private val _uiState = MutableStateFlow<MovieReviewsUiState>(MovieReviewsUiState.Loading)
    val uiState: StateFlow<MovieReviewsUiState> = _uiState.asStateFlow()

    var movieId: Int = initialMovieId
        private set

    init {
        load(initialMovieId)
    }

    fun load(movieId: Int = this.movieId) {
        this.movieId = movieId
        if (movieId <= 0) {
            _uiState.value = MovieReviewsUiState.Error("Invalid movie ID")
            return
        }
        _uiState.value = MovieReviewsUiState.Success(
            getReviewsUseCase(movieId).cachedIn(viewModelScope)
        )
    }

    fun retry() = load(movieId)
}
