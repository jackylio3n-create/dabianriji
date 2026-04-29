package com.tracker.bowel.ui.calendar

import java.time.LocalDate
import java.time.YearMonth

data class CalendarUiState(
    val visibleMonth: YearMonth,
    val selectedDate: LocalDate,
    val today: LocalDate,
    val daysWithLogs: Set<LocalDate>,
    val selectedDateLogs: List<CalendarLogEntryUi>,
) {
    val selectedDateEntryCount: Int
        get() = selectedDateLogs.size
}

data class CalendarLogEntryUi(
    val id: String,
    val timeText: String,
    val meridiemText: String,
    val dateLabel: String,
)
