package me.hirarkipratama.starter.movies.data.remote.dto

import com.google.gson.annotations.SerializedName

data class GenreListDto(@SerializedName("genres") val genres: List<GenreDto>?)
data class GenreDto(val id: Int?, val name: String?)

data class PagedMovieDto(
    val page: Int?,
    @SerializedName("results") val results: List<MovieDto>?,
    @SerializedName("total_pages") val totalPages: Int?,
)
data class MovieDto(
    val id: Int?, val title: String?, val overview: String?,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("release_date") val releaseDate: String?,
    @SerializedName("vote_average") val voteAverage: Double?,
)

data class MovieDetailDto(
    val id: Int?, val title: String?, val overview: String?,
    @SerializedName("poster_path") val posterPath: String?,
    @SerializedName("backdrop_path") val backdropPath: String?,
    @SerializedName("release_date") val releaseDate: String?,
    @SerializedName("vote_average") val voteAverage: Double?,
    val runtime: Int? = null,
    val genres: List<GenreDto>? = null,
    val tagline: String? = null,
    @SerializedName("vote_count") val voteCount: Int? = null,
    @SerializedName("original_language") val originalLanguage: String? = null,
    @SerializedName("production_companies") val productionCompanies: List<ProductionCompanyDto>? = null,
)

data class ProductionCompanyDto(
    val id: Int? = null,
    val name: String? = null,
    @SerializedName("logo_path") val logoPath: String? = null,
)

data class VideoListDto(val results: List<VideoDto>?)
data class VideoDto(val id: String?, val key: String?, val name: String?, val site: String?, val type: String?, val official: Boolean?)

data class ReviewPageDto(val page: Int?, val results: List<ReviewDto>?, @SerializedName("total_pages") val totalPages: Int?)
data class ReviewDto(
    val id: String?,
    val author: String?,
    val content: String?,
    val url: String?,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("updated_at") val updatedAt: String?,
    @SerializedName("author_details") val authorDetails: AuthorDetailsDto?,
)
data class AuthorDetailsDto(
    val username: String?,
    val rating: Double?,
    @SerializedName("avatar_path") val avatarPath: String?,
)
