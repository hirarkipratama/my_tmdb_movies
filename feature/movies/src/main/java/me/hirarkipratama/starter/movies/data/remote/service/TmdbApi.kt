package me.hirarkipratama.starter.movies.data.remote.service

import me.hirarkipratama.starter.movies.data.remote.dto.*
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TmdbApi {
    @GET("3/genre/movie/list")
    suspend fun getGenres(@Query("language") language: String = "en-US"): GenreListDto

    @GET("3/discover/movie")
    suspend fun discoverMovies(
        @Query("with_genres") genreId: Int,
        @Query("page") page: Int,
        @Query("include_adult") includeAdult: Boolean = false,
        @Query("language") language: String = "en-US",
        @Query("sort_by") sortBy: String = "popularity.desc",
    ): PagedMovieDto

    @GET("3/movie/{movie_id}")
    suspend fun getMovieDetail(@Path("movie_id") movieId: Int, @Query("language") language: String = "en-US"): MovieDetailDto

    @GET("3/movie/{movie_id}/videos")
    suspend fun getMovieVideos(@Path("movie_id") movieId: Int, @Query("language") language: String = "en-US"): VideoListDto

    @GET("3/movie/{movie_id}/reviews")
    suspend fun getMovieReviews(
        @Path("movie_id") movieId: Int,
        @Query("page") page: Int,
        @Query("language") language: String = "en-US",
    ): ReviewPageDto
}
