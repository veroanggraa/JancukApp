package dev.veroanggra.jancukapp

import android.app.Application
import dev.veroanggra.jancukapp.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

/**
 * Release-variant placeholder. Before shipping to real users, install a
 * production App Check provider here (Play Integrity is the usual choice)
 * — the debug provider only works for devices registered in the Firebase
 * console, which won't scale past this dev/demo setup.
 */
class JancukApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@JancukApplication)
            modules(appModule)
        }
    }
}
