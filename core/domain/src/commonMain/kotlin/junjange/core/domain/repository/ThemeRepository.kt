package junjange.core.domain.repository

import junjange.core.domain.model.ThemeMode
import kotlinx.coroutines.flow.StateFlow

interface ThemeRepository {
    /** 저장된 화면 테마. 앱이 첫 화면을 그리기 전에 바로 읽을 수 있게 늘 값을 들고 있다. */
    val themeMode: StateFlow<ThemeMode>

    suspend fun saveThemeMode(mode: ThemeMode): Result<Unit>
}
