package me.hirarkipratama.starter.movies.presentation.discovery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import me.hirarkipratama.starter.movies.domain.usecase.GetDiscoverMoviesUseCase

class DiscoverMoviesViewModel(
    private val getDiscoverMoviesUseCase: GetDiscoverMoviesUseCase,
    initialGenreId: Int = 0,
) : ViewModel() {
    private val _uiState = MutableStateFlow<DiscoverMoviesUiState>(DiscoverMoviesUiState.Loading)
    val uiState: StateFlow<DiscoverMoviesUiState> = _uiState.asStateFlow()

    var genreId: Int = initialGenreId
        private set

    init {
        setGenre(initialGenreId)
    }

    fun setGenre(newGenreId: Int) {
        genreId = newGenreId
        _uiState.value = DiscoverMoviesUiState.Loading
        val movies = getDiscoverMoviesUseCase(newGenreId).cachedIn(viewModelScope)
        _uiState.value = DiscoverMoviesUiState.Success(movies)
    }

    fun changeGenre(newGenreId: Int) = setGenre(newGenreId)

    fun retry() = setGenre(genreId)
}
