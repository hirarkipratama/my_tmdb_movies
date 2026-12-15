package me.hirarkipratama.starter.movies.domain.usecase

import me.hirarkipratama.starter.movies.data.repository.MovieRepository

class GetMovieReviewsUseCase(private val repository: MovieRepository) {
    operator fun invoke(movieId: Int, language: String = "en-US") = repository.getMovieReviews(movieId, language)
}
