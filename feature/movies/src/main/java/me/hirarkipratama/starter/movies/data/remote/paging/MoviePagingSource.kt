package me.hirarkipratama.starter.movies.data.remote.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import me.hirarkipratama.starter.movies.data.mapper.MovieMappers
import me.hirarkipratama.starter.movies.data.remote.datasource.MovieDataSource
import me.hirarkipratama.starter.movies.domain.model.Movie
import retrofit2.HttpException

class MoviePagingSource(private val dataSource: MovieDataSource, private val genreId: Int, private val language: String = "en-US") : PagingSource<Int, Movie>() {
    private val seenMovieIds = mutableSetOf<Int>()

    override fun getRefreshKey(state: PagingState<Int, Movie>): Int? = state.anchorPosition?.let { position ->
        state.closestPageToPosition(position)?.prevKey?.plus(1)
            ?: state.closestPageToPosition(position)?.nextKey?.minus(1)
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Movie> {
        val page = params.key ?: 1
        return try {
            val response = dataSource.discoverMovies(genreId, page, language)
            val movies = response.results.orEmpty()
                .map(MovieMappers::movie)
                .filter { seenMovieIds.add(it.id) }
            val reachedEnd = movies.isEmpty() || response.totalPages?.let { page >= it } == true
            LoadResult.Page(movies, if (page == 1) null else page - 1, if (reachedEnd) null else page + 1)
        } catch (error: Exception) { LoadResult.Error(error) }
    }
}
