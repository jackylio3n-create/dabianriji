package com.tracker.bowel.data.repository

import com.tracker.bowel.data.local.BowelLogDao
import com.tracker.bowel.data.local.BowelLogEntity
import com.tracker.bowel.domain.model.BowelLog
import com.tracker.bowel.domain.repository.BowelLogRepository
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class OfflineBowelLogRepository(
    private val bowelLogDao: BowelLogDao,
) : BowelLogRepository {
    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    override fun observeLogsByDate(date: LocalDate): Flow<List<BowelLog>> =
        bowelLogDao.observeLogsByDate(date.asStorageKey())
            .map { entities -> entities.map { entity -> entity.toDomainModel() } }

    override fun observeLogCountByDate(date: LocalDate): Flow<Int> =
        bowelLogDao.observeLogCountByDate(date.asStorageKey())

    override fun observeDaysWithLogsInMonth(month: YearMonth): Flow<Set<LocalDate>> {
        val startDate = month.atDay(1).asStorageKey()
        val endDate = month.atEndOfMonth().asStorageKey()
        return bowelLogDao.observeLoggedDatesInRange(startDate, endDate)
            .map { dates -> dates.map(LocalDate::parse).toSet() }
    }

    override suspend fun addLog(loggedAt: ZonedDateTime) {
        bowelLogDao.insert(
            BowelLogEntity(
                id = UUID.randomUUID().toString(),
                loggedAtEpochMillis = loggedAt.toInstant().toEpochMilli(),
                localDate = loggedAt.toLocalDate().asStorageKey(),
            ),
        )
    }

    override suspend fun deleteLog(id: String) {
        bowelLogDao.deleteById(id)
    }

    private fun LocalDate.asStorageKey(): String = format(dateFormatter)

    private fun BowelLogEntity.toDomainModel(): BowelLog = BowelLog(
        id = id,
        loggedAtEpochMillis = loggedAtEpochMillis,
        date = LocalDate.parse(localDate, dateFormatter),
        note = note,
    )
}
