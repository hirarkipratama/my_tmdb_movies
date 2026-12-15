package me.hirarkipratama.starter.shared.di

import com.chuckerteam.chucker.api.ChuckerInterceptor
import com.google.gson.Gson
import me.hirarkipratama.starter.core.base.BaseModules
import me.hirarkipratama.starter.shared.data.local.datastore.UserPreferenceDataSource
import me.hirarkipratama.starter.shared.data.local.datastore.UserPreferenceDataSourceImpl
import me.hirarkipratama.starter.shared.data.local.datastore.UserPreferenceFactory
import me.hirarkipratama.starter.shared.data.remote.NetworkClient
import me.hirarkipratama.starter.shared.domain.ClearUserDataUseCase
import me.hirarkipratama.starter.shared.domain.GetCurrentUserUseCase
import me.hirarkipratama.starter.shared.domain.GetUserTokenUseCase
import me.hirarkipratama.starter.shared.domain.SaveAuthDataUseCase
import me.hirarkipratama.starter.shared.domain.SaveUserDataUseCase
import me.hirarkipratama.starter.shared.repository.UserPreferenceRepository
import me.hirarkipratama.starter.shared.repository.UserPreferenceRepositoryImpl
import kotlinx.coroutines.Dispatchers
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.Module
import org.koin.dsl.module

/**
Example Dummy
 **/


object SharedModules : BaseModules {
    override fun getModules(): List<Module> =
        listOf(remote, local, dataSource, repository, sharedUseCase, common)

    private val remote = module {
        single { ChuckerInterceptor.Builder(androidContext()).build() }
        single { NetworkClient(get(), get()) }
    }

    private val local = module {
        single { UserPreferenceFactory(androidContext()).create() }
    }

    private val dataSource = module {
        single<UserPreferenceDataSource> { UserPreferenceDataSourceImpl(get(), get()) }
    }

    private val repository = module {
        single<UserPreferenceRepository> { UserPreferenceRepositoryImpl(get()) }
    }

    private val sharedUseCase = module {
        single { GetUserTokenUseCase(get(), Dispatchers.IO) }
        single { SaveAuthDataUseCase(get(), Dispatchers.IO) }
        single { GetCurrentUserUseCase(get(), Dispatchers.IO) }
        single { SaveUserDataUseCase(get(), Dispatchers.IO) }
        single { ClearUserDataUseCase(get(), Dispatchers.IO) }
    }
    private val common = module {
        single { Gson() }
    }
}