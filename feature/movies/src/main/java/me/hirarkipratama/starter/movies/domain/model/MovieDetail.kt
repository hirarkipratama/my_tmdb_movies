package me.hirarkipratama.starter.movies.domain.model

data class MovieDetail(
    val id: Int,
    val title: String,
    val overview: String,
    val posterPath: String?,
    val backdropPath: String?,
    val releaseDate: String,
    val voteAverage: Double,
    val runtime: Int?,
    val genres: List<MovieGenre>,
    val tagline: String = "",
    val voteCount: Int = 0,
    val originalLanguage: String = "",
    val productionCompanies: List<ProductionCompany> = emptyList(),
)

data class ProductionCompany(
    val id: Int,
    val name: String,
    val logoPath: String?,
)
