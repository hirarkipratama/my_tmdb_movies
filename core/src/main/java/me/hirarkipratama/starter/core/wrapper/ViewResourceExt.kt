package me.hirarkipratama.starter.core.wrapper

import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.StateFlow

@Composable
fun <T> StateFlow<ViewResource<T>>.collectAsStateWithLifecycle(
    minActiveState: Lifecycle.State = Lifecycle.State.STARTED
): State<ViewResource<T>> {
    return collectAsStateWithLifecycle(
        lifecycleOwner = LocalLifecycleOwner.current,
        minActiveState = minActiveState
    )
}

@Composable
fun <T> ResourceHandler(
    resource: ViewResource<T>,
    onLoading: @Composable (data: T?) -> Unit = {},
    onSuccess: @Composable (data: T) -> Unit,
    onError: @Composable (exception: Exception, data: T?) -> Unit = { _, _ -> },
    onEmpty: @Composable (data: T?, message: String?) -> Unit = { _, _ -> }
) {
    when (resource) {
        is ViewResource.Loading -> onLoading(resource.payload)
        is ViewResource.Success -> onSuccess(resource.data)
        is ViewResource.Error -> onError(resource.exception ?: Exception(resource.message), resource.payload)
        is ViewResource.Empty -> onEmpty(resource.payload, resource.message)
    }
}
