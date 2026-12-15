package me.hirarkipratama.starter.shared.data.model.request

import com.google.gson.annotations.SerializedName

/**
Example dummy
 **/
data class WatchlistRequest(
    @SerializedName("movie_id")
    val movieId: String,
)
