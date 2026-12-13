package junjange.core.domain.usecase

import junjange.core.domain.model.ThemeMode
import junjange.core.domain.repository.ThemeRepository
import kotlinx.coroutines.flow.StateFlow

class GetThemeModeUseCase(
    private val repository: ThemeRepository,
) {
    operator fun invoke(): StateFlow<ThemeMode> = repository.themeMode
}
