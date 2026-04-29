package com.tracker.bowel.common.formatter

import com.tracker.bowel.common.time.TimeProvider
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

class BowelLogDateTimeFormatter(
    private val timeProvider: TimeProvider,
) {
    private val locale = Locale.ENGLISH
    private val homeTimeFormatter = DateTimeFormatter.ofPattern("HH:mm", locale)
    private val homeDateFormatter = DateTimeFormatter.ofPattern("EEEE, MMM d", locale)
    private val listTimeFormatter = DateTimeFormatter.ofPattern("h:mm", locale)
    private val amPmFormatter = DateTimeFormatter.ofPattern("a", locale)
    private val shortDateFormatter = DateTimeFormatter.ofPattern("MMM d", locale)
    private val selectedDateFormatter = DateTimeFormatter.ofPattern("EEEE, MMM d", locale)
    private val monthTitleFormatter = DateTimeFormatter.ofPattern("MMM", locale)

    fun formatHomeTime(epochMillis: Long): String = Instant.ofEpochMilli(epochMillis)
        .atZone(timeProvider.zoneId())
        .format(homeTimeFormatter)

    fun formatHomeTimeText(dateTime: java.time.ZonedDateTime): String = dateTime.format(homeTimeFormatter)

    fun formatHomeDateText(dateTime: java.time.ZonedDateTime): String =
        dateTime.format(homeDateFormatter).uppercase(locale)

    fun formatLogTime(epochMillis: Long): String = Instant.ofEpochMilli(epochMillis)
        .atZone(timeProvider.zoneId())
        .format(listTimeFormatter)

    fun formatAmPm(epochMillis: Long): String = Instant.ofEpochMilli(epochMillis)
        .atZone(timeProvider.zoneId())
        .format(amPmFormatter)

    fun formatDateLabel(date: LocalDate): String {
        val today = timeProvider.today()
        return when (date) {
            today -> "Today"
            today.minusDays(1) -> "Yesterday"
            else -> date.format(shortDateFormatter).uppercase(locale)
        }
    }

    fun formatSelectedDate(date: LocalDate): String =
        date.format(selectedDateFormatter).uppercase(locale)

    fun formatMonthTitle(month: YearMonth): String =
        month.atDay(1).format(monthTitleFormatter).uppercase(locale)

    fun formatEntryCount(count: Int): String = if (count == 1) {
        "1 Entry"
    } else {
        "$count Entries"
    }
}
