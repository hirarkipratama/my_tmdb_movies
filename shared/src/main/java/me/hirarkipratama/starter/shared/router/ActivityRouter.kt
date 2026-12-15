package me.hirarkipratama.starter.shared.router

import android.content.Context
import android.content.Intent

interface ActivityRouter {
    fun genreActivity(context: Context): Intent
    fun discoverMoviesActivity(context: Context, genreId: Int, genreName: String): Intent
    fun movieDetailActivity(context: Context, movieId: Int, movieTitle: String): Intent
    fun movieReviewsActivity(context: Context, movieId: Int, movieTitle: String): Intent
}
