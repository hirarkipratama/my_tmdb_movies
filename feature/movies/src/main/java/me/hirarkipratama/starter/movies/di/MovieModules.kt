package me.hirarkipratama.starter.movies.di

import me.hirarkipratama.starter.core.base.FeatureModules
import me.hirarkipratama.starter.movies.data.remote.TmdbNetworkClient
import me.hirarkipratama.starter.movies.data.remote.datasource.*
import me.hirarkipratama.starter.movies.data.remote.service.TmdbApi
import me.hirarkipratama.starter.movies.data.repository.*
import me.hirarkipratama.starter.movies.domain.usecase.*
import me.hirarkipratama.starter.movies.presentation.genres.GenreViewModel
import me.hirarkipratama.starter.movies.presentation.discovery.DiscoverMoviesViewModel
import me.hirarkipratama.starter.movies.presentation.detail.MovieDetailsViewModel
import me.hirarkipratama.starter.movies.presentation.reviews.MovieReviewsViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.core.module.Module
import org.koin.dsl.module

object MovieModules : FeatureModules {
    override fun getModules(): List<Module> = listOf(repositories, viewModels, dataSources, useCases, network)

    override val repositories: Module = module { single<MovieRepository> { MovieRepositoryImpl(get()) } }
    override val viewModels: Module = module {
        viewModel { GenreViewModel(get()) }
        viewModel { params -> DiscoverMoviesViewModel(get(), params.get()) }
        viewModel { params -> MovieDetailsViewModel(get(), params.get(), get()) }
        viewModel { params -> MovieReviewsViewModel(get(), params.get()) }
    }
    override val dataSources: Module = module { single<MovieDataSource> { MovieDataSourceImpl(get()) } }
    override val useCases: Module = module {
        single { GetGenresUseCase(get()) }
        single { GetMovieGenresUseCase(get()) }
        single { GetMovieDetailUseCase(get()) }
        single { GetMovieVideosUseCase(get()) }
        single { GetDiscoverMoviesUseCase(get()) }
        single { GetMovieReviewsUseCase(get()) }
    }
    override val network: Module = module {
        single<TmdbNetworkClient> { TmdbNetworkClient(androidContext()) }
        single<TmdbApi> { get<TmdbNetworkClient>().create(TmdbApi::class.java) }
    }
}
