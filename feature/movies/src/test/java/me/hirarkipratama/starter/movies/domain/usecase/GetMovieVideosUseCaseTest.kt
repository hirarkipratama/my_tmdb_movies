package me.hirarkipratama.starter.movies.domain.usecase

import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import me.hirarkipratama.starter.core.exception.ApiErrorException
import me.hirarkipratama.starter.core.wrapper.DataResource
import me.hirarkipratama.starter.movies.data.repository.MovieRepository
import me.hirarkipratama.starter.movies.domain.model.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GetMovieVideosUseCaseTest {
    private val repository = FakeVideoRepository(flowOf(DataResource.Success(emptyList())))
    private val useCase = GetMovieVideosUseCase(repository)

    @Test fun `official trailer is prioritized`() {
        val official = video("official", "Trailer", true)
        val standard = video("standard", "Trailer", false)
        assertEquals("official", useCase.selectTrailer(listOf(standard, official))?.key)
    }

    @Test fun `trailer is preferred before teaser`() {
        val teaser = video("teaser", "Teaser", false)
        val trailer = video("trailer", "Trailer", false)
        assertEquals("trailer", useCase.selectTrailer(listOf(teaser, trailer))?.key)
    }

    @Test fun `teaser is fallback before other videos`() {
        val clip = video("clip", "Clip", false)
        val teaser = video("teaser", "Teaser", false)
        assertEquals("teaser", useCase.selectTrailer(listOf(clip, teaser))?.key)
    }

    @Test fun `no videos returns unavailable`() {
        assertNull(useCase.selectTrailer(emptyList()))
    }

    @Test fun `missing key and non-youtube videos are excluded`() {
        val missingKey = video("", "Trailer", true)
        val otherSite = video("valid", "Trailer", true).copy(site = "Vimeo")
        assertNull(useCase.selectTrailer(listOf(missingKey, otherSite)))
    }

    @Test fun `successful video retrieval`() = runTest {
        repository.videoResult = flowOf(DataResource.Success(listOf(video("youtube-key", "Trailer", true))))
        var payload: List<MovieVideo>? = null
        useCase(42).collect { result ->
            if (result is DataResource.Success) payload = result.payload
        }
        assertEquals(1, payload?.size)
    }

    @Test fun `network failure is preserved`() = runTest {
        repository.videoResult = flowOf(DataResource.Error(ApiErrorException("Offline", 503)))
        var error: DataResource<List<MovieVideo>>? = null
        useCase(42).collect { error = it }
        assert(error is DataResource.Error)
    }

    private fun video(key: String, type: String, official: Boolean) =
        MovieVideo(id = key, key = key, name = type, site = "YouTube", type = type, official = official)
}

private class FakeVideoRepository(var videoResult: Flow<DataResource<List<MovieVideo>>>) : MovieRepository {
    override suspend fun getGenres(language: String): Flow<DataResource<List<MovieGenre>>> = flowOf()
    override suspend fun getMovieDetail(movieId: Int, language: String): Flow<DataResource<MovieDetail>> = flowOf()
    override suspend fun getMovieVideos(movieId: Int, language: String): Flow<DataResource<List<MovieVideo>>> = videoResult
    override fun getDiscoverMovies(genreId: Int, language: String): Flow<PagingData<Movie>> = flowOf()
    override fun getMovieReviews(movieId: Int, language: String): Flow<PagingData<MovieReview>> = flowOf()
}
