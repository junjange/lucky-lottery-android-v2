package junjange.core.local.datasource

import com.russhwolf.settings.Settings
import junjange.core.data.datasource.ThemeLocalDataSource
import junjange.core.data.util.suspendRunCatching

internal class ThemeLocalDataSourceImpl(
    private val settings: Settings,
) : ThemeLocalDataSource {
    override fun getThemeMode(): String? = settings.getStringOrNull(KEY_THEME_MODE)

    override suspend fun saveThemeMode(name: String): Result<Unit> = suspendRunCatching { settings.putString(KEY_THEME_MODE, name) }

    private companion object {
        const val KEY_THEME_MODE = "theme_mode"
    }
}
