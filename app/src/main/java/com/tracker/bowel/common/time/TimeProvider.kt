package com.tracker.bowel.common.time

import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlinx.coroutines.flow.Flow

interface TimeProvider {
    fun now(): ZonedDateTime

    fun today(): LocalDate

    fun zoneId(): ZoneId

    fun observeCurrentMinute(): Flow<ZonedDateTime>

    fun observeCurrentDate(): Flow<LocalDate>
}
