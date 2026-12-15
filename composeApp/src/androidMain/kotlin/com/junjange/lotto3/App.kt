package com.junjange.lotto3

import android.app.Application
import androidx.work.Configuration
import com.google.android.gms.ads.MobileAds
import com.junjange.lotto3.di.appModule
import junjange.core.ui.base.BaseViewModel
import junjange.shared.appModules
import junjange.shared.followSavedThemeMode
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.androidx.workmanager.koin.workManagerFactory
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class App :
    Application(),
    Configuration.Provider {
    override fun onCreate() {
        super.onCreate()

        BaseViewModel.isDebugLoggingEnabled = BuildConfig.DEBUG

        startKoin {
            if (BuildConfig.DEBUG) androidLogger(Level.DEBUG)
            androidContext(this@App)
            workManagerFactory()
            modules(listOf(appModule) + appModules(isDebug = BuildConfig.DEBUG))
        }

        followSavedThemeMode()
        MobileAds.initialize(this)
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().build()
}
