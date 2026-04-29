package com.tracker.bowel.domain.usecase

import com.tracker.bowel.domain.repository.BowelLogRepository
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.flow.Flow

class ObserveDaysWithLogsInMonthUseCase(
    private val bowelLogRepository: BowelLogRepository,
) {
    operator fun invoke(month: YearMonth): Flow<Set<LocalDate>> =
        bowelLogRepository.observeDaysWithLogsInMonth(month)
}
