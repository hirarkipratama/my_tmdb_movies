package me.hirarkipratama.starter.movies.presentation.detail

import androidx.paging.PagingData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import me.hirarkipratama.starter.core.exception.ApiErrorException
import me.hirarkipratama.starter.core.wrapper.DataResource
import me.hirarkipratama.starter.movies.data.repository.MovieRepository
import me.hirarkipratama.starter.movies.domain.model.Movie
import me.hirarkipratama.starter.movies.domain.model.MovieDetail
import me.hirarkipratama.starter.movies.domain.model.MovieGenre
import me.hirarkipratama.starter.movies.domain.model.MovieReview
import me.hirarkipratama.starter.movies.domain.model.MovieVideo
import me.hirarkipratama.starter.movies.domain.usecase.GetMovieDetailUseCase
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MovieDetailsViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test fun `initial state is loading`() = runTest {
        val vm = MovieDetailsViewModel(GetMovieDetailUseCase(FakeRepository(flowOf(DataResource.Success(detail())))), 42)
        assertTrue(vm.uiState.value is MovieDetailsUiState.Loading)
    }

    @Test fun `successful detail retrieval`() = runTest {
        val detail = detail()
        val vm = MovieDetailsViewModel(GetMovieDetailUseCase(FakeRepository(flowOf(DataResource.Success(detail)))), 42)
        advanceUntilIdle()
        assertEquals(MovieDetailsUiState.Success(detail), vm.uiState.value)
    }

    @Test fun `failure and retry`() = runTest {
        val repository = FakeRepository(flowOf(DataResource.Error(ApiErrorException("Server error", 500))))
        val vm = MovieDetailsViewModel(GetMovieDetailUseCase(repository), 42)
        advanceUntilIdle()
        assertTrue(vm.uiState.value is MovieDetailsUiState.Error)

        val detail = detail()
        repository.detailResult = flowOf(DataResource.Success(detail))
        vm.retry()
        advanceUntilIdle()
        assertEquals(MovieDetailsUiState.Success(detail), vm.uiState.value)
    }

    @Test fun `invalid movie id`() = runTest {
        val vm = MovieDetailsViewModel(GetMovieDetailUseCase(FakeRepository(flowOf(DataResource.Success(detail())))), 0)
        advanceUntilIdle()
        assertEquals("Invalid movie ID", (vm.uiState.value as MovieDetailsUiState.Error).message)
    }

    private fun detail() = MovieDetail(
        id = 42,
        title = "Example",
        overview = "",
        posterPath = null,
        backdropPath = null,
        releaseDate = "",
        voteAverage = 0.0,
        runtime = null,
        genres = emptyList(),
        tagline = "",
    )
}

private class FakeRepository(var detailResult: Flow<DataResource<MovieDetail>>) : MovieRepository {
    override suspend fun getGenres(language: String): Flow<DataResource<List<MovieGenre>>> = flowOf()
    override suspend fun getMovieDetail(movieId: Int, language: String): Flow<DataResource<MovieDetail>> = detailResult
    override suspend fun getMovieVideos(movieId: Int, language: String): Flow<DataResource<List<MovieVideo>>> = flowOf()
    override fun getDiscoverMovies(genreId: Int, language: String): Flow<PagingData<Movie>> = flowOf()
    override fun getMovieReviews(movieId: Int, language: String): Flow<PagingData<MovieReview>> = flowOf()
}
