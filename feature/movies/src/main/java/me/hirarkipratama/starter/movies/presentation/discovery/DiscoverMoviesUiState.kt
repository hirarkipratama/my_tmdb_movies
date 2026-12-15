package me.hirarkipratama.starter.movies.presentation.discovery

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import me.hirarkipratama.starter.movies.domain.model.Movie

sealed interface DiscoverMoviesUiState {
    data object Loading : DiscoverMoviesUiState
    data class Success(val movies: Flow<PagingData<Movie>>) : DiscoverMoviesUiState
}
