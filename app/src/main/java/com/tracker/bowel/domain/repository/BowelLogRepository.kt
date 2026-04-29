package com.tracker.bowel.domain.repository

import com.tracker.bowel.domain.model.BowelLog
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZonedDateTime
import kotlinx.coroutines.flow.Flow

interface BowelLogRepository {
    fun observeLogsByDate(date: LocalDate): Flow<List<BowelLog>>

    fun observeLogCountByDate(date: LocalDate): Flow<Int>

    fun observeDaysWithLogsInMonth(month: YearMonth): Flow<Set<LocalDate>>

    suspend fun addLog(loggedAt: ZonedDateTime)

    suspend fun deleteLog(id: String)
}
