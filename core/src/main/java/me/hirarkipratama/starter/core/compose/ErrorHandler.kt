package me.hirarkipratama.starter.core.compose

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import me.hirarkipratama.starter.core.exception.FieldErrorException
import me.hirarkipratama.starter.core.utils.getErrorMessage
import me.hirarkipratama.starter.core.wrapper.ViewResource

@Composable
fun ErrorHandler(
    resource: ViewResource<*>,
    onFieldError: (FieldErrorException) -> Unit = {},
) {
    if (resource is ViewResource.Error) {
        val exception = resource.exception
        if (exception is FieldErrorException) {
            LaunchedEffect(resource) { onFieldError(exception) }
        } else if (exception != null) {
            val context = LocalContext.current
            LaunchedEffect(resource) {
                Toast.makeText(context, context.getErrorMessage(exception), Toast.LENGTH_SHORT).show()
            }
        }
    }
}
