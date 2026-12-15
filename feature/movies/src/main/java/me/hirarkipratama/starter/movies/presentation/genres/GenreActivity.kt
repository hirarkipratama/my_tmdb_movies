package me.hirarkipratama.starter.movies.presentation.genres

import android.content.Intent
import androidx.compose.runtime.Composable
import me.hirarkipratama.starter.core.base.BaseComposeActivity
import me.hirarkipratama.starter.movies.presentation.discovery.DiscoverMoviesActivity
import org.koin.android.ext.android.inject

class GenreActivity : BaseComposeActivity<GenreViewModel>() {
    override val viewModel: GenreViewModel by inject()

    private var navigationPending = false

    @Composable
    override fun Content() {
        GenreScreen(viewModel = viewModel) { genre ->
            if (!navigationPending) {
                navigationPending = true
                viewModel.selectGenre(genre.id)
                startActivity(Intent(this, DiscoverMoviesActivity::class.java).apply {
                    putExtra(DiscoverMoviesActivity.EXTRA_GENRE_ID, genre.id)
                    putExtra(DiscoverMoviesActivity.EXTRA_GENRE_NAME, genre.name)
                })
            }
        }
    }

    override fun onResume() {
        super.onResume()
        navigationPending = false
    }
}
