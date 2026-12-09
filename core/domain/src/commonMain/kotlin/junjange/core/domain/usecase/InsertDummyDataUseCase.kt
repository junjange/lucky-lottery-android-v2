package junjange.core.domain.usecase

import junjange.core.domain.repository.DevDataRepository

class InsertDummyDataUseCase(
    private val repository: DevDataRepository,
) {
    suspend operator fun invoke(): Result<Unit> = repository.replaceWithDummyData()
}
