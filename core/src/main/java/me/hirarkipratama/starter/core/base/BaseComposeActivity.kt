package me.hirarkipratama.starter.core.base

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import me.hirarkipratama.starter.core.utils.getErrorMessage
import me.hirarkipratama.starter.styling.theme.AppTheme

abstract class BaseComposeActivity<VM : ViewModel> : ComponentActivity() {

    protected abstract val viewModel: VM

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme {
                Content()
            }
        }
        observeData()
    }

    @Composable
    abstract fun Content()

    open fun observeData() {
    }

    fun enableHomeAsBack() {
        actionBar?.setDisplayHomeAsUpEnabled(true)
    }

    open fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    @Composable
    fun ShowError(exception: Exception) {
        val context = LocalContext.current
        LaunchedEffect(exception) {
            Toast.makeText(context, context.getErrorMessage(exception), Toast.LENGTH_SHORT).show()
        }
    }
}
