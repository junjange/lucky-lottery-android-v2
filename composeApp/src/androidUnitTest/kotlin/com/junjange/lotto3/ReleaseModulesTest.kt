package com.junjange.lotto3

import junjange.core.data.di.devDataModule
import junjange.core.domain.model.ThemeMode
import junjange.core.domain.repository.ThemeRepository
import junjange.core.domain.usecase.GetThemeModeUseCase
import junjange.core.domain.usecase.InsertDummyDataUseCase
import junjange.core.domain.usecase.SaveThemeModeUseCase
import junjange.feature.setting.SettingViewModel
import junjange.feature.setting.di.settingViewModelModule
import junjange.shared.appModules
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.koin.dsl.koinApplication
import org.koin.dsl.module

/**
 * 릴리스 빌드의 모듈 구성. [KoinModulesTest]는 디버그 목록만 정적으로 검증해서, 개발용 모듈이 빠진
 * 릴리스 구성에서 설정 화면을 만들 수 있는지는 보지 못한다.
 */
class ReleaseModulesTest {
    @Test
    fun `개발용 데이터 모듈은 디버그 목록에만 있다`() {
        assertTrue(devDataModule in appModules(isDebug = true))
        assertFalse(devDataModule in appModules(isDebug = false))
    }

    @Test
    fun `개발용 모듈 없이도 설정 ViewModel을 만든다`() {
        val koin =
            koinApplication {
                modules(
                    settingViewModelModule,
                    module {
                        single<ThemeRepository> { FakeThemeRepository() }
                        factory { GetThemeModeUseCase(get()) }
                        factory { SaveThemeModeUseCase(get()) }
                    },
                )
            }.koin

        assertNull(koin.getOrNull<InsertDummyDataUseCase>())
        assertNotNull(koin.get<SettingViewModel>())
    }

    private class FakeThemeRepository : ThemeRepository {
        override val themeMode: StateFlow<ThemeMode> = MutableStateFlow(ThemeMode.System)

        override suspend fun saveThemeMode(mode: ThemeMode): Result<Unit> = Result.success(Unit)
    }
}
