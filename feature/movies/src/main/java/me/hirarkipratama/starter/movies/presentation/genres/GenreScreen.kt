package me.hirarkipratama.starter.movies.presentation.genres

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import me.hirarkipratama.starter.movies.domain.model.MovieGenre
import me.hirarkipratama.starter.styling.theme.AppTheme

@Composable
fun GenreScreen(viewModel: GenreViewModel, onGenreSelected: (MovieGenre) -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    GenreContent(state = state, onRetry = viewModel::retry, onGenreSelected = onGenreSelected)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenreContent(
    state: GenreUiState,
    onRetry: () -> Unit,
    onGenreSelected: (MovieGenre) -> Unit,
) {
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        when (state) {
            GenreUiState.Loading -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            GenreUiState.Empty -> StatusContent(
                modifier = Modifier.padding(padding),
                message = "No movie genres available",
                actionText = "Retry",
                onAction = onRetry,
            )

            is GenreUiState.Error -> StatusContent(
                modifier = Modifier.padding(padding),
                message = "Unable to load movie genres",
                actionText = "Retry",
                onAction = onRetry,
            )

            is GenreUiState.Success -> LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item(span = { androidx.compose.foundation.lazy.grid.GridItemSpan(maxLineSpan) }) {
                    Column(modifier = Modifier.padding(bottom = 14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Explore", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text("Choose a genre", style = MaterialTheme.typography.displaySmall)
                        Text("Find a film for the mood you’re in.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                items(state.genres, key = { it.id }) { genre ->
                    Card(
                        onClick = { onGenreSelected(genre) },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 112.dp)
                            .semantics { contentDescription = "Discover movies in ${genre.name}" },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.BottomStart) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(Modifier.size(width = 28.dp, height = 2.dp))
                                Text(genre.name, style = MaterialTheme.typography.titleMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusContent(
    modifier: Modifier = Modifier,
    message: String,
    actionText: String,
    onAction: () -> Unit,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(message, textAlign = TextAlign.Center, modifier = Modifier.padding(24.dp))
            Button(onClick = onAction, modifier = Modifier.heightIn(min = 48.dp)) { Text(actionText) }
        }
    }
}
