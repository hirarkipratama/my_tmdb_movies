package me.hirarkipratama.starter.movies.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import me.hirarkipratama.starter.core.wrapper.DataResource
import me.hirarkipratama.starter.movies.domain.usecase.GetMovieDetailUseCase
import me.hirarkipratama.starter.movies.domain.usecase.GetMovieVideosUseCase

class MovieDetailsViewModel(
    private val getMovieDetailUseCase: GetMovieDetailUseCase,
    initialMovieId: Int = 0,
    private val getMovieVideosUseCase: GetMovieVideosUseCase? = null,
) : ViewModel() {
    private val _uiState = MutableStateFlow<MovieDetailsUiState>(MovieDetailsUiState.Loading)
    val uiState: StateFlow<MovieDetailsUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null
    var movieId: Int = initialMovieId
        private set

    init {
        load(initialMovieId)
    }

    fun load(movieId: Int = this.movieId) {
        this.movieId = movieId
        if (movieId <= 0) {
            loadJob?.cancel()
            _uiState.value = MovieDetailsUiState.Error("Invalid movie ID")
            return
        }
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.value = MovieDetailsUiState.Loading
            getMovieDetailUseCase(movieId).collect { result ->
                _uiState.value = when (result) {
                    is DataResource.Success -> {
                        val detail = result.payload
                        if (detail == null) {
                            MovieDetailsUiState.Error("Movie details unavailable")
                        } else {
                            val success = MovieDetailsUiState.Success(detail, trailerLoading = getMovieVideosUseCase != null)
                            loadVideos(movieId, detail)
                            success
                        }
                    }
                    is DataResource.Error -> MovieDetailsUiState.Error(
                        result.message ?: "Unable to load movie details",
                        result.exception,
                    )
                }
            }
        }
    }

    private fun loadVideos(movieId: Int, detail: me.hirarkipratama.starter.movies.domain.model.MovieDetail) {
        val useCase = getMovieVideosUseCase ?: return
        viewModelScope.launch {
            useCase(movieId).collect { result ->
                val current = _uiState.value
                val baseState = if (current is MovieDetailsUiState.Success) current
                else MovieDetailsUiState.Success(detail)
                _uiState.value = when (result) {
                    is DataResource.Success -> {
                        val selected = useCase.selectTrailer(result.payload.orEmpty())
                        baseState.copy(trailer = selected, trailerLoading = false, trailerError = null)
                    }
                    is DataResource.Error -> baseState.copy(
                        trailerLoading = false,
                        trailerError = result.message ?: "Unable to load trailers",
                    )
                }
            }
        }
    }

    fun retry() = load(movieId)
}
