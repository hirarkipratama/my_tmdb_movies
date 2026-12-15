package me.hirarkipratama.starter.movies.presentation.genres

import androidx.lifecycle.SavedStateHandle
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
import me.hirarkipratama.starter.core.exception.NoInternetConnectionException
import me.hirarkipratama.starter.core.wrapper.DataResource
import me.hirarkipratama.starter.movies.data.repository.MovieRepository
import me.hirarkipratama.starter.movies.domain.model.Movie
import me.hirarkipratama.starter.movies.domain.model.MovieDetail
import me.hirarkipratama.starter.movies.domain.model.MovieGenre
import me.hirarkipratama.starter.movies.domain.model.MovieReview
import me.hirarkipratama.starter.movies.domain.model.MovieVideo
import me.hirarkipratama.starter.movies.domain.usecase.GetMovieGenresUseCase
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class GenreViewModelTest {
    private val dispatcher = StandardTestDispatcher()

    @Before fun setUp() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test fun `success loads genres`() = runTest {
        val vm = GenreViewModel(GetMovieGenresUseCase(FakeRepository(
            flowOf(DataResource.Success(listOf(MovieGenre(28, "Action"))))
        )))
        advanceUntilIdle()
        assertEquals(GenreUiState.Success(listOf(MovieGenre(28, "Action"))), vm.uiState.value)
    }

    @Test fun `empty response`() = runTest {
        val vm = GenreViewModel(GetMovieGenresUseCase(FakeRepository(
            flowOf(DataResource.Success(emptyList()))
        )))
        advanceUntilIdle()
        assertEquals(GenreUiState.Empty, vm.uiState.value)
    }

    @Test fun `selected genre survives saved state`() {
        val handle = SavedStateHandle()
        val vm = GenreViewModel(GetMovieGenresUseCase(FakeRepository(flowOf(DataResource.Success(emptyList())))), handle)
        vm.selectGenre(28)
        assertEquals(28, vm.selectedGenreId)
        assertEquals(28, GenreViewModel(GetMovieGenresUseCase(FakeRepository(flowOf(DataResource.Success(emptyList())))), handle).selectedGenreId)
    }

    @Test fun `api failure`() = runTest {
        val vm = GenreViewModel(GetMovieGenresUseCase(FakeRepository(
            flowOf(DataResource.Error(ApiErrorException("Unauthorized", 401)))
        )))
        advanceUntilIdle()
        assertTrue(vm.uiState.value is GenreUiState.Error)
    }

    @Test fun `network failure and retry`() = runTest {
        val repository = FakeRepository(flowOf(DataResource.Error(NoInternetConnectionException())))
        val vm = GenreViewModel(GetMovieGenresUseCase(repository))
        advanceUntilIdle()
        assertTrue(vm.uiState.value is GenreUiState.Error)

        repository.genreResult = flowOf(DataResource.Success(listOf(MovieGenre(35, "Comedy"))))
        vm.retry()
        advanceUntilIdle()
        assertEquals(GenreUiState.Success(listOf(MovieGenre(35, "Comedy"))), vm.uiState.value)
    }
}

private class FakeRepository(var genreResult: Flow<DataResource<List<MovieGenre>>>) : MovieRepository {
    override suspend fun getGenres(language: String) = genreResult
    override suspend fun getMovieDetail(movieId: Int, language: String): Flow<DataResource<MovieDetail>> = flowOf()
    override suspend fun getMovieVideos(movieId: Int, language: String): Flow<DataResource<List<MovieVideo>>> = flowOf()
    override fun getDiscoverMovies(genreId: Int, language: String): Flow<PagingData<Movie>> = flowOf()
    override fun getMovieReviews(movieId: Int, language: String): Flow<PagingData<MovieReview>> = flowOf()
}
