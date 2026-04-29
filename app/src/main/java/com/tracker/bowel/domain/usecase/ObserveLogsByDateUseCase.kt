package com.tracker.bowel.domain.usecase

import com.tracker.bowel.domain.model.BowelLog
import com.tracker.bowel.domain.repository.BowelLogRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

class ObserveLogsByDateUseCase(
    private val bowelLogRepository: BowelLogRepository,
) {
    operator fun invoke(date: LocalDate): Flow<List<BowelLog>> =
        bowelLogRepository.observeLogsByDate(date)
}
