package junjange.shared

import junjange.core.ui.base.BaseViewModel
import org.koin.core.context.startKoin
import kotlin.experimental.ExperimentalNativeApi
import kotlin.native.Platform

@OptIn(ExperimentalNativeApi::class)
fun startKoinApp() {
    val isDebug = Platform.isDebugBinary
    BaseViewModel.isDebugLoggingEnabled = isDebug
    startKoin {
        modules(appModules(isDebug))
    }
    followSavedThemeMode()
}
