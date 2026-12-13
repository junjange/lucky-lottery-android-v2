package junjange.core.data.repository

import junjange.core.data.datasource.ThemeLocalDataSource
import junjange.core.domain.model.ThemeMode
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ThemeRepositoryImplTest {
    private class FakeSource(
        var saved: String? = null,
        val fails: Boolean = false,
    ) : ThemeLocalDataSource {
        override fun getThemeMode(): String? = saved

        override suspend fun saveThemeMode(name: String): Result<Unit> =
            if (fails) {
                Result.failure(IllegalStateException("save failed"))
            } else {
                saved = name
                Result.success(Unit)
            }
    }

    @Test
    fun startsWithSystemWhenNothingSaved() {
        assertEquals(ThemeMode.System, ThemeRepositoryImpl(FakeSource()).themeMode.value)
    }

    @Test
    fun readsTheSavedModeBeforeAnyScreen() {
        assertEquals(ThemeMode.Dark, ThemeRepositoryImpl(FakeSource(saved = "Dark")).themeMode.value)
    }

    @Test
    fun unknownSavedValueFallsBackToSystem() {
        assertEquals(ThemeMode.System, ThemeRepositoryImpl(FakeSource(saved = "Sepia")).themeMode.value)
    }

    @Test
    fun savingUpdatesTheMode() =
        runTest {
            val source = FakeSource()
            val repository = ThemeRepositoryImpl(source)
            repository.saveThemeMode(ThemeMode.Light)
            assertEquals(ThemeMode.Light, repository.themeMode.value)
            assertEquals("Light", source.saved)
        }

    @Test
    fun failedSaveKeepsTheOldMode() =
        runTest {
            val repository = ThemeRepositoryImpl(FakeSource(saved = "Dark", fails = true))
            repository.saveThemeMode(ThemeMode.Light)
            assertEquals(ThemeMode.Dark, repository.themeMode.value)
        }
}
