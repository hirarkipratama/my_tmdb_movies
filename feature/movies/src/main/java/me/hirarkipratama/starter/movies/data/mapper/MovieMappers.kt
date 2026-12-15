package me.hirarkipratama.starter.movies.data.mapper

import me.hirarkipratama.starter.movies.data.remote.dto.*
import me.hirarkipratama.starter.movies.domain.model.*

object MovieMappers {
    fun genre(dto: GenreDto) = MovieGenre(dto.id ?: 0, dto.name.orEmpty())

    fun movie(dto: MovieDto) = Movie(
        dto.id ?: 0,
        dto.title.orEmpty(),
        dto.overview.orEmpty(),
        dto.posterPath,
        dto.backdropPath,
        dto.releaseDate.orEmpty(),
        dto.voteAverage ?: 0.0,
    )

    fun detail(dto: MovieDetailDto) = MovieDetail(
        dto.id ?: 0,
        dto.title.orEmpty(),
        dto.overview.orEmpty(),
        dto.posterPath,
        dto.backdropPath,
        dto.releaseDate.orEmpty(),
        dto.voteAverage ?: 0.0,
        dto.runtime,
        dto.genres.orEmpty().filter { it.id != null }.map(::genre),
        dto.tagline.orEmpty(),
        dto.voteCount ?: 0,
        dto.originalLanguage.orEmpty(),
        dto.productionCompanies.orEmpty()
            .filter { !it.name.isNullOrBlank() }
            .map { ProductionCompany(it.id ?: 0, it.name.orEmpty(), it.logoPath) },
    )

    fun video(dto: VideoDto) = MovieVideo(
        dto.id.orEmpty(), dto.key.orEmpty(), dto.name.orEmpty(),
        dto.site.orEmpty(), dto.type.orEmpty(), dto.official ?: false,
    )

    fun review(dto: ReviewDto) = MovieReview(
        dto.id.orEmpty(),
        dto.author.orEmpty(),
        dto.content.orEmpty(),
        dto.url.orEmpty(),
        dto.createdAt.orEmpty(),
        dto.updatedAt,
        AuthorDetails(
            dto.authorDetails?.username,
            dto.authorDetails?.rating,
            dto.authorDetails?.avatarPath,
        ),
    )
}
