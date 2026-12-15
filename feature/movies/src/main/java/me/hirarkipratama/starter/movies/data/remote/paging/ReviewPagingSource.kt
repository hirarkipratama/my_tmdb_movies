package me.hirarkipratama.starter.movies.data.remote.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import me.hirarkipratama.starter.movies.data.mapper.MovieMappers
import me.hirarkipratama.starter.movies.data.remote.datasource.MovieDataSource
import me.hirarkipratama.starter.movies.domain.model.MovieReview
import retrofit2.HttpException
import java.io.IOException

class ReviewPagingSource(private val dataSource: MovieDataSource, private val movieId: Int, private val language: String = "en-US") : PagingSource<Int, MovieReview>() {
    override fun getRefreshKey(state: PagingState<Int, MovieReview>): Int? = state.anchorPosition?.let { position ->
        state.closestPageToPosition(position)?.prevKey?.plus(1)
            ?: state.closestPageToPosition(position)?.nextKey?.minus(1)
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, MovieReview> {
        val page = params.key ?: 1
        return try {
            val response = dataSource.getMovieReviews(movieId, page, language)
            val reviews = response.results.orEmpty().map(MovieMappers::review).distinctBy { it.id }
            val reachedEnd = page >= (response.totalPages ?: page) || reviews.isEmpty()
            LoadResult.Page(reviews, if (page == 1) null else page - 1, if (reachedEnd) null else page + 1)
        } catch (error: IOException) { LoadResult.Error(error) }
        catch (error: HttpException) { LoadResult.Error(error) }
    }
}
