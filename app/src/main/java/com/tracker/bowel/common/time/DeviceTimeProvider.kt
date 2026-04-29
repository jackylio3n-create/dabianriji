package com.tracker.bowel.common.time

import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class DeviceTimeProvider : TimeProvider {
    override fun now(): ZonedDateTime = ZonedDateTime.now(zoneId())

    override fun today(): LocalDate = now().toLocalDate()

    override fun zoneId(): ZoneId = ZoneId.systemDefault()

    override fun observeCurrentMinute(): Flow<ZonedDateTime> = flow {
        while (true) {
            val currentTime = now().truncatedTo(ChronoUnit.MINUTES)
            emit(currentTime)
            delay(Duration.between(now(), currentTime.plusMinutes(1)).toMillis())
        }
    }.distinctUntilChanged()

    override fun observeCurrentDate(): Flow<LocalDate> = observeCurrentMinute()
        .map(ZonedDateTime::toLocalDate)
        .distinctUntilChanged()
}
