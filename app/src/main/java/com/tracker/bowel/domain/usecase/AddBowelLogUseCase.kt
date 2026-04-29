package com.tracker.bowel.domain.usecase

import com.tracker.bowel.common.time.TimeProvider
import com.tracker.bowel.domain.repository.BowelLogRepository

class AddBowelLogUseCase(
    private val bowelLogRepository: BowelLogRepository,
    private val timeProvider: TimeProvider,
) {
    suspend operator fun invoke() {
        bowelLogRepository.addLog(timeProvider.now())
    }
}
