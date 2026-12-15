package me.hirarkipratama.starter.movies.presentation.reviews

import android.os.Bundle
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.bumptech.glide.Glide
import me.hirarkipratama.starter.movies.BuildConfig
import me.hirarkipratama.starter.movies.data.remote.TmdbImageUrl
import me.hirarkipratama.starter.movies.domain.model.MovieReview
import me.hirarkipratama.starter.movies.domain.usecase.GetMovieReviewsUseCase
import me.hirarkipratama.starter.styling.theme.AppTheme
import org.koin.android.ext.android.inject

class MovieReviewsActivity : ComponentActivity() {
    companion object {
        const val EXTRA_MOVIE_ID = "movie_id"
        const val EXTRA_MOVIE_TITLE = "movie_title"
    }

    private val getReviewsUseCase: GetMovieReviewsUseCase by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val movieId = intent.getIntExtra(EXTRA_MOVIE_ID, 0)
        val title = intent.getStringExtra(EXTRA_MOVIE_TITLE).takeUnless { it.isNullOrBlank() } ?: "Reviews"
        val viewModel = MovieReviewsViewModel(getReviewsUseCase, movieId)
        setContent { AppTheme { MovieReviewsScreen(title, viewModel) } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieReviewsScreen(title: String, viewModel: MovieReviewsViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        when (val current = state) {
            is MovieReviewsUiState.Loading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            is MovieReviewsUiState.Error -> StatusContent(Modifier.padding(padding), current.message, "Retry") { viewModel.retry() }
            is MovieReviewsUiState.Success -> ReviewPagingContent(Modifier.padding(padding), title, current.reviews)
        }
    }
}

@Composable
private fun ReviewPagingContent(modifier: Modifier, title: String, reviewsFlow: kotlinx.coroutines.flow.Flow<androidx.paging.PagingData<MovieReview>>) {
    val reviews = reviewsFlow.collectAsLazyPagingItems()

    when (reviews.loadState.refresh) {
        is LoadState.Loading -> Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        is LoadState.Error -> StatusContent(modifier, "Unable to load reviews", "Retry") { reviews.retry() }
        is LoadState.NotLoading -> {
            if (reviews.itemCount == 0) StatusContent(modifier, "No audience reviews have been posted for this movie yet", "Retry") { reviews.retry() }
            else LazyColumn(modifier = modifier.fillMaxSize(), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                item {
                    Column(Modifier.padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("Audience notes", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Text("Reviews", style = MaterialTheme.typography.headlineMedium)
                        Text(title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                items(count = reviews.itemCount, key = reviews.itemKey { it.id }) { index ->
                    reviews[index]?.let { ReviewCard(it) }
                }
                item {
                    when (reviews.loadState.append) {
                        is LoadState.Loading -> Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
                        is LoadState.Error -> Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Unable to load more reviews", textAlign = TextAlign.Center)
                            Button(onClick = { reviews.retry() }) { Text("Retry") }
                        }
                        else -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun ReviewCard(review: MovieReview) {
    var expanded by remember { mutableStateOf(false) }
    Card(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Avatar(review.authorDetails.avatarPath)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(review.author.ifBlank { "Anonymous" }, style = MaterialTheme.typography.titleMedium)
                    if (!review.authorDetails.username.isNullOrBlank()) Text("@${review.authorDetails.username}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                review.authorDetails.rating?.let { rating ->
                    Text("★ ${"%.1f".format(rating)}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                }
            }
            Text(
                review.content.ifBlank { "Review content unavailable" },
                style = MaterialTheme.typography.bodyLarge,
                maxLines = if (expanded) Int.MAX_VALUE else 8,
                overflow = TextOverflow.Ellipsis,
            )
            if (review.content.length > 500) TextButton(onClick = { expanded = !expanded }, modifier = Modifier.padding(0.dp)) { Text(if (expanded) "Show less" else "Read full review") }
            Text("${formatDate(review.createdAt)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun Avatar(path: String?) {
    AndroidView(
        factory = { context -> ImageView(context).apply {
            scaleType = ImageView.ScaleType.CENTER_CROP
            clipToOutline = true
        } },
        update = { image ->
            val avatar = path?.let {
                if (it.startsWith("http", ignoreCase = true)) it
                else TmdbImageUrl.build(BuildConfig.TMDB_IMAGE_BASE_URL, it, "original")
            }
            Glide.with(image).load(avatar).circleCrop().into(image)
        },
        modifier = Modifier.size(44.dp).clip(CircleShape),
    )
}

@Composable
private fun StatusContent(modifier: Modifier, message: String, actionText: String, onAction: () -> Unit) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(message, textAlign = TextAlign.Center, modifier = Modifier.padding(24.dp))
            Button(onClick = onAction) { Text(actionText) }
        }
    }
}

private fun formatDate(value: String): String = value.substringBefore('T').ifBlank { "Unavailable" }
