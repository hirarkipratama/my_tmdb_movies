package me.hirarkipratama.starter.movies.domain.model

data class AuthorDetails(
    val username: String?,
    val rating: Double?,
    val avatarPath: String?,
)

data class MovieReview(
    val id: String,
    val author: String,
    val content: String,
    val url: String,
    val createdAt: String,
    val updatedAt: String?,
    val authorDetails: AuthorDetails,
)
