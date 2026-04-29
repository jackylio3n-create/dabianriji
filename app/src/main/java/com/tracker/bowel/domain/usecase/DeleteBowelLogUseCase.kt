package com.tracker.bowel.domain.usecase

import com.tracker.bowel.domain.repository.BowelLogRepository

class DeleteBowelLogUseCase(
    private val bowelLogRepository: BowelLogRepository,
) {
    suspend operator fun invoke(id: String) {
        bowelLogRepository.deleteLog(id)
    }
}
