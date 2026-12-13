package junjange.shared

import junjange.core.data.di.devDataModule
import junjange.core.data.di.repositoryModule
import junjange.core.domain.di.useCaseModule
import junjange.core.local.di.localModules
import junjange.core.ocr.di.ocrModule
import junjange.core.remote.di.RemoteConfig
import junjange.core.remote.di.remoteDataSourceModule
import junjange.core.remote.di.remoteModule
import junjange.feature.home.di.homeViewModelModule
import junjange.feature.mynumber.di.myNumberViewModelModule
import junjange.feature.notification.di.notificationViewModelModule
import junjange.feature.setting.di.settingViewModelModule
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * 두 플랫폼이 함께 쓰는 Koin 모듈 전체. Android(App)와 iOS(startKoinApp)가 같은 목록으로 시작한다.
 * 플랫폼에만 있는 것(Android 알림 설정 등)은 각자 앞에 더한다.
 *
 * @param isDebug 디버그 빌드인지. true일 때만 HTTP 로그를 남기고 개발용 데이터 모듈을 넣는다.
 */
fun appModules(isDebug: Boolean): List<Module> =
    buildList {
        add(module { single { RemoteConfig(logHttp = isDebug) } })
        addAll(localModules)
        add(remoteModule)
        add(remoteDataSourceModule)
        add(repositoryModule)
        add(useCaseModule)
        add(ocrModule)
        add(homeViewModelModule)
        add(myNumberViewModelModule)
        add(notificationViewModelModule)
        add(settingViewModelModule)
        if (isDebug) add(devDataModule)
    }
