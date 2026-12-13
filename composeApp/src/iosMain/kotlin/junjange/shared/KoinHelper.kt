package junjange.shared

import junjange.core.local.di.localModules
import junjange.core.ocr.di.ocrModule
import junjange.core.remote.di.RemoteConfig
import junjange.core.ui.base.BaseViewModel
import junjange.feature.home.HomeViewModel
import junjange.feature.mynumber.di.myNumberViewModelModule
import junjange.feature.notification.NotificationViewModel
import junjange.feature.setting.SettingViewModel
import org.koin.core.context.startKoin
import org.koin.dsl.module
import kotlin.experimental.ExperimentalNativeApi
import kotlin.native.Platform

private val iosViewModelModule =
    module {
        factory { HomeViewModel(get(), get(), get(), get()) }
        factory { SettingViewModel(get(), get(), get()) }
        factory { NotificationViewModel(get(), get(), get()) }
    }

@OptIn(ExperimentalNativeApi::class)
fun startKoinApp() {
    val isDebug = Platform.isDebugBinary
    BaseViewModel.isDebugLoggingEnabled = isDebug
    startKoin {
        modules(
            buildList {
                add(module { single { RemoteConfig(logHttp = isDebug) } })
                addAll(localModules)
                add(ocrModule)
                add(myNumberViewModelModule)
                addAll(sharedModules)
                add(iosViewModelModule)
            },
        )
    }
    followSavedThemeMode()
}
