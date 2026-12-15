package me.hirarkipratama.starter.movies.presentation.genres

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import me.hirarkipratama.starter.core.wrapper.DataResource
import me.hirarkipratama.starter.movies.domain.usecase.GetMovieGenresUseCase

class GenreViewModel(
    private val getGenresUseCase: GetMovieGenresUseCase,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
) : ViewModel() {
    private val _uiState = MutableStateFlow<GenreUiState>(GenreUiState.Loading)
    val uiState: StateFlow<GenreUiState> = _uiState.asStateFlow()
    private var loadJob: Job? = null

    companion object {
        private const val SELECTED_GENRE_ID = "selected_genre_id"
    }

    val selectedGenreId: Int
        get() = savedStateHandle[SELECTED_GENRE_ID] ?: 0

    fun selectGenre(genreId: Int) {
        savedStateHandle[SELECTED_GENRE_ID] = genreId
    }

    init {
        loadGenres()
    }

    fun loadGenres() {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            _uiState.value = GenreUiState.Loading
            getGenresUseCase().collect { result ->
                _uiState.value = when (result) {
                    is DataResource.Success -> {
                        val genres = result.payload.orEmpty()
                        if (genres.isEmpty()) GenreUiState.Empty else GenreUiState.Success(genres)
                    }
                    is DataResource.Error -> GenreUiState.Error(
                        result.exception ?: Exception(result.message ?: "Unable to load genres")
                    )
                }
            }
        }
    }

    fun retry() {
        loadJob?.cancel()
        loadJob = null
        loadGenres()
    }
}
