package com.tracker.bowel.domain.usecase

import com.tracker.bowel.domain.repository.BowelLogRepository
import java.time.LocalDate
import kotlinx.coroutines.flow.Flow

class ObserveLogCountByDateUseCase(
    private val bowelLogRepository: BowelLogRepository,
) {
    operator fun invoke(date: LocalDate): Flow<Int> =
        bowelLogRepository.observeLogCountByDate(date)
}
