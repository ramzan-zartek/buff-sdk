package com.android.tvapp

import android.util.Log
import androidx.multidex.MultiDexApplication
import com.android.tvapp.di.appModules
import com.buffup.sdk.ui.log.BuffLogger
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class App : MultiDexApplication() {

    var isBuffSdkInitialized: Boolean = false

    override fun onCreate() {
        super.onCreate()
        initKoin()
    }

    private fun initKoin() {
        startKoin {
            if (BuildConfig.DEBUG) androidLogger(Level.ERROR)
            androidContext(applicationContext)
            modules(appModules)
        }
        BuffLogger.subscribe {
            Log.d("BuffLog", it)
        }
    }
}
