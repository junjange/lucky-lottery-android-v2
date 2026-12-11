package junjange.core.data.repository

import junjange.core.data.datasource.ThemeLocalDataSource
import junjange.core.domain.model.ThemeMode
import junjange.core.domain.repository.ThemeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ThemeRepositoryImpl(
    private val localDataSource: ThemeLocalDataSource,
) : ThemeRepository {
    private val mode =
        MutableStateFlow(
            ThemeMode.entries.firstOrNull { it.name == localDataSource.getThemeMode() } ?: ThemeMode.System,
        )

    override val themeMode: StateFlow<ThemeMode> = mode.asStateFlow()

    // 저장에 실패하면 화면도 바꾸지 않는다. 다음 실행에 다른 테마로 열리지 않게 한다.
    override suspend fun saveThemeMode(mode: ThemeMode): Result<Unit> =
        localDataSource.saveThemeMode(mode.name).onSuccess { this.mode.value = mode }
}
