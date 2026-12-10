package dev.veroanggra.jancukapp

import android.app.Application
import com.google.firebase.Firebase
import com.google.firebase.appcheck.appCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import dev.veroanggra.jancukapp.di.appModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

/**
 * Debug-variant only: also installs App Check's debug provider so local/dev
 * runs can pass Firebase's App Check enforcement for AI Logic (enforced by
 * default since Nov 2026). The first run prints a debug token to Logcat
 * (search for "DebugAppCheckProvider") that must be registered in the
 * Firebase console under App Check > this app > Manage debug tokens before
 * requests will actually succeed.
 */
class JancukApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@JancukApplication)
            modules(appModule)
        }
        Firebase.appCheck.installAppCheckProviderFactory(DebugAppCheckProviderFactory.getInstance())
    }
}
