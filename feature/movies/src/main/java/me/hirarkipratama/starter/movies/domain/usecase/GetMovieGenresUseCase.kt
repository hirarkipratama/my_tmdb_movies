package me.hirarkipratama.starter.movies.domain.usecase

import me.hirarkipratama.starter.movies.data.repository.MovieRepository

class GetMovieGenresUseCase(private val repository: MovieRepository) {
    suspend operator fun invoke(language: String = "en-US") = repository.getGenres(language)
}
