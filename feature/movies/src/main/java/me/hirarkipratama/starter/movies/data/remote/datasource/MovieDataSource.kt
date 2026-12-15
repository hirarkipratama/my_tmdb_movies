package me.hirarkipratama.starter.movies.data.remote.datasource

import me.hirarkipratama.starter.movies.data.remote.dto.*
import me.hirarkipratama.starter.movies.data.remote.service.TmdbApi

interface MovieDataSource {
    suspend fun getGenres(language: String = "en-US"): GenreListDto
    suspend fun discoverMovies(genreId: Int, page: Int, language: String = "en-US"): PagedMovieDto
    suspend fun getMovieDetail(movieId: Int, language: String = "en-US"): MovieDetailDto
    suspend fun getMovieVideos(movieId: Int, language: String = "en-US"): VideoListDto
    suspend fun getMovieReviews(movieId: Int, page: Int, language: String = "en-US"): ReviewPageDto
}

class MovieDataSourceImpl(private val api: TmdbApi) : MovieDataSource {
    override suspend fun getGenres(language: String) = api.getGenres(language)
    override suspend fun discoverMovies(genreId: Int, page: Int, language: String) = api.discoverMovies(genreId, page, language = language)
    override suspend fun getMovieDetail(movieId: Int, language: String) = api.getMovieDetail(movieId, language)
    override suspend fun getMovieVideos(movieId: Int, language: String) = api.getMovieVideos(movieId, language)
    override suspend fun getMovieReviews(movieId: Int, page: Int, language: String) = api.getMovieReviews(movieId, page, language)
}
