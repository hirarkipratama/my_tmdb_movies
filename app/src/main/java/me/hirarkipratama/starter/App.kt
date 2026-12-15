package me.hirarkipratama.starter

import android.app.Application
import me.hirarkipratama.starter.di.AppModules
import me.hirarkipratama.starter.shared.di.SharedModules
import me.hirarkipratama.starter.movies.di.MovieModules
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@App)
            modules(
                AppModules.getModules() +
                        SharedModules.getModules() +
                        MovieModules.getModules()

            )
        }

    }
}