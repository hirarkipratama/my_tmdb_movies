package me.hirarkipratama.starter.core.utils

import android.content.Context
import me.hirarkipratama.starter.core.exception.ApiErrorException
import me.hirarkipratama.starter.core.exception.NoInternetConnectionException

fun Context.getErrorMessage(exception : Exception): String {
    return when (exception) {
        is NoInternetConnectionException -> getString(me.hirarkipratama.starter.styling.R.string.message_error_no_internet)
        is ApiErrorException -> exception.message.orEmpty()
        else -> getString(me.hirarkipratama.starter.styling.R.string.message_error_unknown)
    }
}