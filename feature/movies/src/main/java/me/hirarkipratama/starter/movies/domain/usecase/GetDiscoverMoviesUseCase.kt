package me.hirarkipratama.starter.movies.domain.usecase

import me.hirarkipratama.starter.movies.data.repository.MovieRepository

class GetDiscoverMoviesUseCase(private val repository: MovieRepository) {
    operator fun invoke(genreId: Int, language: String = "en-US") = repository.getDiscoverMovies(genreId, language)
}
