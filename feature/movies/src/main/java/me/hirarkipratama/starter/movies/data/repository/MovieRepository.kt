package me.hirarkipratama.starter.movies.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import me.hirarkipratama.starter.core.wrapper.DataResource
import me.hirarkipratama.starter.movies.data.mapper.MovieMappers
import me.hirarkipratama.starter.movies.data.remote.datasource.MovieDataSource
import me.hirarkipratama.starter.movies.data.remote.paging.MoviePagingSource
import me.hirarkipratama.starter.movies.data.remote.paging.ReviewPagingSource
import me.hirarkipratama.starter.movies.domain.model.*
import me.hirarkipratama.starter.shared.repository.Repository

interface MovieRepository {
    suspend fun getGenres(language: String = "en-US"): Flow<DataResource<List<MovieGenre>>>
    suspend fun getMovieDetail(movieId: Int, language: String = "en-US"): Flow<DataResource<MovieDetail>>
    suspend fun getMovieVideos(movieId: Int, language: String = "en-US"): Flow<DataResource<List<MovieVideo>>>
    fun getDiscoverMovies(genreId: Int, language: String = "en-US"): Flow<PagingData<Movie>>
    fun getMovieReviews(movieId: Int, language: String = "en-US"): Flow<PagingData<MovieReview>>
}

class MovieRepositoryImpl(private val dataSource: MovieDataSource) : MovieRepository, Repository() {
    override suspend fun getGenres(language: String): Flow<DataResource<List<MovieGenre>>> = flow {
        emit(safeNetworkCall {
            dataSource.getGenres(language).genres.orEmpty()
                .filter { it.id != null && !it.name.isNullOrBlank() }
                .map(MovieMappers::genre)
        })
    }

    override suspend fun getMovieDetail(movieId: Int, language: String): Flow<DataResource<MovieDetail>> = flow {
        emit(safeNetworkCall { MovieMappers.detail(dataSource.getMovieDetail(movieId, language)) })
    }

    override suspend fun getMovieVideos(movieId: Int, language: String): Flow<DataResource<List<MovieVideo>>> = flow {
        emit(safeNetworkCall {
            dataSource.getMovieVideos(movieId, language).results.orEmpty()
                .filter { it.site.equals("YouTube", true) }
                .map(MovieMappers::video)
        })
    }

    override fun getDiscoverMovies(genreId: Int, language: String): Flow<PagingData<Movie>> = Pager(
        config = PagingConfig(pageSize = 20, enablePlaceholders = false),
        pagingSourceFactory = { MoviePagingSource(dataSource, genreId, language) },
    ).flow

    override fun getMovieReviews(movieId: Int, language: String): Flow<PagingData<MovieReview>> = Pager(
        config = PagingConfig(pageSize = 20, enablePlaceholders = false),
        pagingSourceFactory = { ReviewPagingSource(dataSource, movieId, language) },
    ).flow
}
