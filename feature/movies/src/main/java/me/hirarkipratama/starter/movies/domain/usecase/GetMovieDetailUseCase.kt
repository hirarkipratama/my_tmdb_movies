package me.hirarkipratama.starter.movies.domain.usecase

import me.hirarkipratama.starter.movies.data.repository.MovieRepository

class GetMovieDetailUseCase(private val repository: MovieRepository) {
    suspend operator fun invoke(movieId: Int, language: String = "en-US") = repository.getMovieDetail(movieId, language)
}
