package me.hirarkipratama.starter.movies.presentation.discovery

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.bumptech.glide.Glide
import me.hirarkipratama.starter.movies.BuildConfig
import me.hirarkipratama.starter.movies.data.remote.TmdbImageUrl
import me.hirarkipratama.starter.movies.domain.model.Movie
import me.hirarkipratama.starter.movies.domain.usecase.GetDiscoverMoviesUseCase
import me.hirarkipratama.starter.movies.presentation.detail.MovieDetailActivity
import me.hirarkipratama.starter.styling.theme.AppTheme
import org.koin.android.ext.android.inject

class DiscoverMoviesActivity : ComponentActivity() {
    companion object {
        const val EXTRA_GENRE_ID = "genre_id"
        const val EXTRA_GENRE_NAME = "genre_name"
        private const val STATE_SCROLL_INDEX = "movie_scroll_index"
        private const val STATE_SCROLL_OFFSET = "movie_scroll_offset"
    }

    private val getDiscoverMoviesUseCase: GetDiscoverMoviesUseCase by inject()
    private var scrollIndex = 0
    private var scrollOffset = 0
    private var navigationPending = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        scrollIndex = savedInstanceState?.getInt(STATE_SCROLL_INDEX, 0) ?: 0
        scrollOffset = savedInstanceState?.getInt(STATE_SCROLL_OFFSET, 0) ?: 0
        val genreId = intent.getIntExtra(EXTRA_GENRE_ID, 0)
        val genreName = intent.getStringExtra(EXTRA_GENRE_NAME).takeUnless { it.isNullOrBlank() } ?: "Discover Movies"

        if (genreId <= 0) {
            setContent { AppTheme { InvalidArgumentScreen("Please select a valid movie genre") { finish() } } }
            return
        }

        val viewModel = DiscoverMoviesViewModel(getDiscoverMoviesUseCase, genreId)
        setContent { AppTheme { DiscoverMoviesScreen(
            genreName,
            viewModel,
            initialScrollIndex = scrollIndex,
            initialScrollOffset = scrollOffset,
            onScrollChanged = { index, offset -> scrollIndex = index; scrollOffset = offset },
        ) { movie ->
            if (!navigationPending) {
                navigationPending = true
                startActivity(Intent(this, MovieDetailActivity::class.java).apply {
                    putExtra(MovieDetailActivity.EXTRA_MOVIE_ID, movie.id)
                    putExtra(MovieDetailActivity.EXTRA_MOVIE_TITLE, movie.title)
                })
            }
        } } }
    }

    override fun onResume() {
        super.onResume()
        navigationPending = false
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_SCROLL_INDEX, scrollIndex)
        outState.putInt(STATE_SCROLL_OFFSET, scrollOffset)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverMoviesScreen(
    genreName: String,
    viewModel: DiscoverMoviesViewModel,
    initialScrollIndex: Int = 0,
    initialScrollOffset: Int = 0,
    onScrollChanged: (Int, Int) -> Unit = { _, _ -> },
    onMovieSelected: (Movie) -> Unit = {},
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        when (val current = state) {
            DiscoverMoviesUiState.Loading -> Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }
            is DiscoverMoviesUiState.Success -> DiscoverMoviesPagingContent(
                modifier = Modifier.padding(padding),
                genreName = genreName,
                moviesFlow = current.movies,
                initialScrollIndex = initialScrollIndex,
                initialScrollOffset = initialScrollOffset,
                onScrollChanged = onScrollChanged,
                onMovieSelected = onMovieSelected,
                onRetry = viewModel::retry,
            )
        }
    }
}

@Composable
private fun DiscoverMoviesPagingContent(
    modifier: Modifier,
    genreName: String,
    moviesFlow: kotlinx.coroutines.flow.Flow<androidx.paging.PagingData<Movie>>,
    initialScrollIndex: Int,
    initialScrollOffset: Int,
    onScrollChanged: (Int, Int) -> Unit,
    onMovieSelected: (Movie) -> Unit,
    onRetry: () -> Unit,
) {
    val movies = moviesFlow.collectAsLazyPagingItems()

    when (movies.loadState.refresh) {
        is LoadState.Loading -> Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        is LoadState.Error -> StatusContent(modifier, "Unable to load movies", "Retry") { movies.retry() }
        is LoadState.NotLoading -> {
            if (movies.itemCount == 0) {
                StatusContent(modifier, "No movies found for this genre", "Retry", onRetry)
            } else {
                val listState = rememberLazyListState(initialScrollIndex, initialScrollOffset)
                LaunchedEffect(listState) {
                    snapshotFlow { listState.firstVisibleItemIndex to listState.firstVisibleItemScrollOffset }
                        .collect { (index, offset) -> onScrollChanged(index, offset) }
                }
                LazyColumn(
                    state = listState,
                    modifier = modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Column(modifier = Modifier.padding(bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text("Now showing", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            Text(genreName, style = MaterialTheme.typography.headlineMedium)
                        }
                    }
                    items(count = movies.itemCount, key = movies.itemKey { it.id }) { index ->
                        movies[index]?.let { movie -> MovieCard(movie, onMovieSelected) }
                    }
                    item {
                        when (movies.loadState.append) {
                            is LoadState.Loading -> Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator()
                            }
                            is LoadState.Error -> Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Unable to load more movies", textAlign = TextAlign.Center)
                                Button(onClick = { movies.retry() }) { Text("Retry") }
                            }
                            else -> Unit
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MovieCard(movie: Movie, onMovieSelected: (Movie) -> Unit) {
    Card(
        onClick = { onMovieSelected(movie) },
        modifier = Modifier
            .fillMaxWidth()
            .height(168.dp)
            .semantics(mergeDescendants = true) {
                role = Role.Button
                contentDescription = "${movie.title}, rating ${"%.1f".format(movie.voteAverage)}"
            },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row {
            AndroidView(
                factory = { context -> ImageView(context).apply {
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    clipToOutline = true
                } },
                update = { image ->
                    val poster = TmdbImageUrl.build(BuildConfig.TMDB_IMAGE_BASE_URL, movie.posterPath)
                    Glide.with(image).load(poster).placeholder(android.R.color.darker_gray).into(image)
                },
                modifier = Modifier.width(112.dp).height(168.dp),
            )
            Column(
                modifier = Modifier.weight(1f).padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(movie.title, style = MaterialTheme.typography.titleMedium, maxLines = 2)
                    Text(
                        movie.releaseDate.ifBlank { "Release date unavailable" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("★", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    Text("${"%.1f".format(movie.voteAverage)}", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun InvalidArgumentScreen(message: String, onBack: () -> Unit) {
    StatusContent(Modifier.fillMaxSize(), message, "Back", onBack)
}

@Composable
private fun StatusContent(modifier: Modifier, message: String, actionText: String, onAction: () -> Unit) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(message, textAlign = TextAlign.Center, modifier = Modifier.padding(24.dp))
            Button(onClick = onAction) { Text(actionText) }
        }
    }
}
