package me.hirarkipratama.starter.core.base

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import me.hirarkipratama.starter.core.utils.getErrorMessage
import me.hirarkipratama.starter.styling.theme.AppTheme

abstract class BaseComposeFragment<VM : ViewModel> : Fragment() {

    protected abstract val viewModel: VM

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View = ComposeView(requireContext()).apply {
        setViewCompositionStrategy(
            androidx.compose.ui.platform.ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
        )
        setContent {
            AppTheme {
                Content()
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeData()
    }

    @Composable
    abstract fun Content()

    open fun observeData() {
    }

    @Composable
    fun ShowError(exception: Exception) {
        val context = LocalContext.current
        LaunchedEffect(exception) {
            Toast.makeText(context, context.getErrorMessage(exception), Toast.LENGTH_SHORT).show()
        }
    }
}
