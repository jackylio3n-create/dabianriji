package com.tracker.bowel.domain.usecase

import com.tracker.bowel.common.time.TimeProvider
import com.tracker.bowel.domain.model.BowelLog
import com.tracker.bowel.domain.repository.BowelLogRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveTodayLogsUseCase(
    private val bowelLogRepository: BowelLogRepository,
    private val timeProvider: TimeProvider,
) {
    operator fun invoke(): Flow<List<BowelLog>> =
        timeProvider.observeCurrentDate().flatMapLatest { date ->
            bowelLogRepository.observeLogsByDate(date)
        }
}
