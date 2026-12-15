package me.hirarkipratama.starter.router

import android.content.Context
import android.content.Intent
import me.hirarkipratama.starter.movies.presentation.genres.GenreActivity
import me.hirarkipratama.starter.movies.presentation.discovery.DiscoverMoviesActivity
import me.hirarkipratama.starter.movies.presentation.detail.MovieDetailActivity
import me.hirarkipratama.starter.movies.presentation.reviews.MovieReviewsActivity
import me.hirarkipratama.starter.shared.router.ActivityRouter

class ActivityRouterImpl : ActivityRouter {
    override fun genreActivity(context: Context): Intent = Intent(context, GenreActivity::class.java)

    override fun discoverMoviesActivity(context: Context, genreId: Int, genreName: String): Intent =
        Intent(context, DiscoverMoviesActivity::class.java).apply {
            putExtra(DiscoverMoviesActivity.EXTRA_GENRE_ID, genreId)
            putExtra(DiscoverMoviesActivity.EXTRA_GENRE_NAME, genreName)
        }

    override fun movieDetailActivity(context: Context, movieId: Int, movieTitle: String): Intent =
        Intent(context, MovieDetailActivity::class.java).apply {
            putExtra(MovieDetailActivity.EXTRA_MOVIE_ID, movieId)
            putExtra(MovieDetailActivity.EXTRA_MOVIE_TITLE, movieTitle)
        }

    override fun movieReviewsActivity(context: Context, movieId: Int, movieTitle: String): Intent =
        Intent(context, MovieReviewsActivity::class.java).apply {
            putExtra(MovieReviewsActivity.EXTRA_MOVIE_ID, movieId)
            putExtra(MovieReviewsActivity.EXTRA_MOVIE_TITLE, movieTitle)
        }

}