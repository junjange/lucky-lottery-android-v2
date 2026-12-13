package junjange.shared

import junjange.core.designsystem.theme.LottoThemeMode
import junjange.core.domain.usecase.GetThemeModeUseCase
import kotlinx.coroutines.MainScope
import org.koin.mp.KoinPlatform

/**
 * 저장된 화면 테마를 첫 화면 전에 읽어 두고, 설정에서 바꾸면 모든 화면이 따라가게 한다.
 * Koin을 시작한 바로 뒤에 한 번 부른다(Android App.onCreate, iOS startKoinApp).
 */
fun followSavedThemeMode() {
    val themeMode = KoinPlatform.getKoin().get<GetThemeModeUseCase>()()
    LottoThemeMode.follow(themeMode, MainScope())
}
