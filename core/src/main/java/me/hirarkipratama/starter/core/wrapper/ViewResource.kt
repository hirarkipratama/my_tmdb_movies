package me.hirarkipratama.starter.core.wrapper

import androidx.compose.runtime.Stable
import java.lang.Exception

@Stable
sealed class ViewResource<T>(
    val payload: T? = null,
    val message: String? = null,
    val exception: Exception? = null,
) {
    class Success<T>(val data: T) : ViewResource<T>(data)
    class Error<T>(exception: Exception?, data: T? = null) : ViewResource<T>(data, exception = exception)
    class Empty<T>(data: T? = null, msg: String? = null) : ViewResource<T>(data, msg)
    class Loading<T>(data: T? = null) : ViewResource<T>(data)
}
