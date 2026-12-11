package junjange.core.domain.usecase

import junjange.core.domain.model.ThemeMode
import junjange.core.domain.repository.ThemeRepository

class SaveThemeModeUseCase(
    private val repository: ThemeRepository,
) {
    suspend operator fun invoke(mode: ThemeMode): Result<Unit> = repository.saveThemeMode(mode)
}
