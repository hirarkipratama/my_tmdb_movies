package me.hirarkipratama.starter.movies.presentation.detail

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.net.Uri
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bumptech.glide.Glide
import me.hirarkipratama.starter.movies.BuildConfig
import me.hirarkipratama.starter.movies.data.remote.TmdbImageUrl
import me.hirarkipratama.starter.movies.domain.model.MovieDetail
import me.hirarkipratama.starter.movies.domain.usecase.GetMovieDetailUseCase
import me.hirarkipratama.starter.movies.domain.usecase.GetMovieVideosUseCase
import me.hirarkipratama.starter.movies.domain.model.MovieVideo
import me.hirarkipratama.starter.movies.presentation.reviews.MovieReviewsActivity
import me.hirarkipratama.starter.styling.theme.AppTheme
import org.koin.android.ext.android.inject

class MovieDetailActivity : ComponentActivity() {
    companion object {
        const val EXTRA_MOVIE_ID = "movie_id"
        const val EXTRA_MOVIE_TITLE = "movie_title"
    }

    private val getDetailUseCase: GetMovieDetailUseCase by inject()
    private val getVideosUseCase: GetMovieVideosUseCase by inject()
    private var navigationPending = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val movieId = intent.getIntExtra(EXTRA_MOVIE_ID, 0)
        val fallbackTitle = intent.getStringExtra(EXTRA_MOVIE_TITLE).orEmpty()
        val viewModel = MovieDetailsViewModel(getDetailUseCase, movieId, getVideosUseCase)
        setContent { AppTheme { MovieDetailsScreen(fallbackTitle, viewModel) } }
    }

    override fun onResume() {
        super.onResume()
        navigationPending = false
    }

    fun navigateToReviews(movieId: Int, title: String) {
        if (navigationPending) return
        navigationPending = true
        startActivity(Intent(this, MovieReviewsActivity::class.java).apply {
            putExtra(MovieReviewsActivity.EXTRA_MOVIE_ID, movieId)
            putExtra(MovieReviewsActivity.EXTRA_MOVIE_TITLE, title)
        })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieDetailsScreen(fallbackTitle: String, viewModel: MovieDetailsViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        when (val current = state) {
            MovieDetailsUiState.Loading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    CircularProgressIndicator()
                    if (fallbackTitle.isNotBlank()) Text(fallbackTitle, style = MaterialTheme.typography.titleMedium)
                }
            }
            is MovieDetailsUiState.Error -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(current.message, textAlign = TextAlign.Center, modifier = Modifier.padding(24.dp))
                    Button(onClick = viewModel::retry) { Text("Retry") }
                }
            }
            is MovieDetailsUiState.Success -> MovieDetailsContent(current, viewModel.movieId, Modifier.padding(padding))
        }
    }
}

@Composable
private fun MovieDetailsContent(state: MovieDetailsUiState.Success, movieId: Int, modifier: Modifier = Modifier) {
    val detail = state.detail
    val context = LocalContext.current
    LazyColumn(modifier = modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 40.dp)) {
        item {
            val backdropPath = detail.backdropPath ?: detail.posterPath
            Box(modifier = Modifier.fillMaxWidth().height(340.dp).background(Color(0xFF20232A))) {
                AndroidView(
                    factory = { ctx -> ImageView(ctx).apply { scaleType = ImageView.ScaleType.CENTER_CROP } },
                    update = { image -> Glide.with(image).load(TmdbImageUrl.build(BuildConfig.TMDB_IMAGE_BASE_URL, backdropPath)).into(image) },
                    modifier = Modifier.fillMaxSize(),
                )
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0x99101318), Color(0xFF111316)))))
            }
        }
        item {
            Row(modifier = Modifier.padding(horizontal = 20.dp).offset(y = (-86).dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Bottom) {
                Card(shape = RoundedCornerShape(8.dp), modifier = Modifier.width(128.dp).height(192.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    AndroidView(
                        factory = { ctx -> ImageView(ctx).apply { scaleType = ImageView.ScaleType.CENTER_CROP } },
                        update = { image -> Glide.with(image).load(TmdbImageUrl.build(BuildConfig.TMDB_IMAGE_BASE_URL, detail.posterPath)).into(image) },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Column(modifier = Modifier.weight(1f).padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(detail.title.ifBlank { "Title unavailable" }, style = MaterialTheme.typography.headlineSmall)
                    if (detail.tagline.isNotBlank()) Text(detail.tagline, style = MaterialTheme.typography.bodyMedium, fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("★ ${"%.1f".format(detail.voteAverage)}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text("${detail.voteCount} votes", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        item {
            Column(modifier = Modifier.padding(horizontal = 20.dp).offset(y = (-56).dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetadataChip(detail.releaseDate.take(4).ifBlank { "TBA" })
                    detail.runtime?.let { MetadataChip(formatRuntime(it)) }
                    if (detail.genres.isNotEmpty()) MetadataChip(detail.genres.first().name)
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Overview", style = MaterialTheme.typography.titleMedium)
                    Text(detail.overview.ifBlank { "Overview unavailable" }, style = MaterialTheme.typography.bodyLarge, color = if (detail.overview.isBlank()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface)
                }

                if (detail.productionCompanies.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Production", style = MaterialTheme.typography.titleMedium)
                        Text(detail.productionCompanies.joinToString(" · ") { it.name }, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Trailer", style = MaterialTheme.typography.titleMedium)
                    when {
                        state.trailerLoading -> Box(Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                        state.trailer != null -> TrailerCard(state.trailer)
                        state.trailerError != null -> Text(state.trailerError, color = MaterialTheme.colorScheme.error)
                        else -> Text("Trailer unavailable", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }

                OutlinedButton(onClick = {
                    (context as? MovieDetailActivity)?.navigateToReviews(movieId, detail.title)
                        ?: context.startActivity(Intent(context, MovieReviewsActivity::class.java).apply {
                            putExtra(MovieReviewsActivity.EXTRA_MOVIE_ID, movieId)
                            putExtra(MovieReviewsActivity.EXTRA_MOVIE_TITLE, detail.title)
                        })
                }, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text("Read reviews") }
            }
        }
    }
}

@Composable
private fun TrailerCard(video: MovieVideo) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clickable {
                val appIntent = Intent(Intent.ACTION_VIEW, Uri.parse("vnd.youtube:${video.key.trim()}"))
                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/watch?v=${video.key.trim()}"))
                try {
                    if (appIntent.resolveActivity(context.packageManager) != null) {
                        context.startActivity(appIntent)
                    } else {
                        context.startActivity(webIntent)
                    }
                } catch (_: ActivityNotFoundException) {
                    try {
                        context.startActivity(webIntent)
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(context, "No app is available to play this trailer", Toast.LENGTH_SHORT).show()
                    }
                }
            },
        shape = RoundedCornerShape(12.dp),
    ) {
        Box(Modifier.fillMaxSize().background(Color(0xFF20232A))) {
            AndroidView(
                factory = { context -> ImageView(context).apply { scaleType = ImageView.ScaleType.CENTER_CROP } },
                update = { image ->
                    Glide.with(image)
                        .load("https://i.ytimg.com/vi/${video.key.trim()}/hqdefault.jpg")
                        .into(image)
                },
                modifier = Modifier.fillMaxSize(),
            )
            Box(Modifier.fillMaxSize().background(Color(0x66000000)), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("▶", color = Color.White, style = MaterialTheme.typography.headlineMedium)
                    Text("Play trailer", color = Color.White, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
private fun MetadataChip(text: String) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Text(text, modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Medium, textAlign = TextAlign.End, modifier = Modifier.padding(start = 16.dp).weight(1f, fill = false))
    }
}

private fun formatRuntime(runtime: Int): String {
    val hours = runtime / 60
    val minutes = runtime % 60
    return if (hours > 0) "${hours}h ${minutes}m" else "${minutes}m"
}
