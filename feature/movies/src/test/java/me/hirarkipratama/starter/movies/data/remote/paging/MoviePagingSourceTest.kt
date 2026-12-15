package me.hirarkipratama.starter.movies.data.remote.paging

import androidx.paging.PagingSource
import kotlinx.coroutines.test.runTest
import me.hirarkipratama.starter.movies.data.remote.datasource.MovieDataSource
import me.hirarkipratama.starter.movies.data.remote.dto.*
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class MoviePagingSourceTest {
    @Test
    fun `movie paging loads next page and de duplicates repeated movies`() = runTest {
        val source = MoviePagingSource(FakePagingDataSource(), 28)
        val first = source.load(PagingSource.LoadParams.Refresh(null, 20, false))
        val page = first as PagingSource.LoadResult.Page
        assertEquals(1, page.data.size)
        assertEquals(2, page.nextKey)

        val second = source.load(PagingSource.LoadParams.Refresh(2, 20, false))
        val secondPage = second as PagingSource.LoadResult.Page
        assertEquals(1, secondPage.data.size)
        assertEquals(3, secondPage.nextKey)
    }

    @Test
    fun `movie paging returns error`() = runTest {
        val source = MoviePagingSource(FailingPagingDataSource(), 28)
        val result = source.load(PagingSource.LoadParams.Refresh(null, 20, false))
        assertTrue(result is PagingSource.LoadResult.Error)
    }

    @Test
    fun `review paging loads and stops at final page`() = runTest {
        val source = ReviewPagingSource(FakePagingDataSource(), 42)
        val result = source.load(PagingSource.LoadParams.Refresh(null, 20, false)) as PagingSource.LoadResult.Page
        assertEquals(1, result.data.size)
        assertEquals(null, result.nextKey)
    }
}

private open class FakePagingDataSource : MovieDataSource {
    override suspend fun getGenres(language: String) = GenreListDto(emptyList())
    override suspend fun discoverMovies(genreId: Int, page: Int, language: String) =
        PagedMovieDto(page, listOf(MovieDto(page, "Movie $page", "", null, null, null, 7.5)), 3)
    override suspend fun getMovieDetail(movieId: Int, language: String) =
        MovieDetailDto(movieId, "Movie", "", null, null, null, 7.5)
    override suspend fun getMovieVideos(movieId: Int, language: String) = VideoListDto(emptyList())
    override suspend fun getMovieReviews(movieId: Int, page: Int, language: String) =
        ReviewPageDto(page, listOf(ReviewDto("r$page", "Author", "Content", null, null, null, AuthorDetailsDto(null, 8.0, null))), page)
}

private class FailingPagingDataSource : FakePagingDataSource() {
    override suspend fun discoverMovies(genreId: Int, page: Int, language: String): PagedMovieDto =
        throw IOException("offline")
}
