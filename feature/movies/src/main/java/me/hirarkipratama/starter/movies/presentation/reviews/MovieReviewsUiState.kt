package me.hirarkipratama.starter.movies.presentation.reviews

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import me.hirarkipratama.starter.movies.domain.model.MovieReview

sealed interface MovieReviewsUiState {
    data object Loading : MovieReviewsUiState
    data class Success(val reviews: Flow<PagingData<MovieReview>>) : MovieReviewsUiState
    data class Error(val message: String) : MovieReviewsUiState
}
