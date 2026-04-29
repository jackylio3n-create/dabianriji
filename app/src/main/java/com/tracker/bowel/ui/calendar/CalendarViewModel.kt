package com.tracker.bowel.ui.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tracker.bowel.common.formatter.BowelLogDateTimeFormatter
import com.tracker.bowel.common.time.TimeProvider
import com.tracker.bowel.domain.model.BowelLog
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CalendarViewModel(
    private val timeProvider: TimeProvider,
    private val formatter: BowelLogDateTimeFormatter,
    private val observeLogsByDate: (LocalDate) -> kotlinx.coroutines.flow.Flow<List<BowelLog>>,
    private val observeDaysWithLogsInMonth: (YearMonth) -> kotlinx.coroutines.flow.Flow<Set<LocalDate>>,
    private val deleteLogById: suspend (String) -> Unit,
) : ViewModel() {
    private val today = MutableStateFlow(timeProvider.today())
    private val visibleMonth = MutableStateFlow(YearMonth.from(today.value))
    private val selectedDate = MutableStateFlow(today.value)

    val uiState = combine(
        today,
        visibleMonth,
        selectedDate,
        visibleMonth.flatMapLatest(observeDaysWithLogsInMonth),
        selectedDate
            .flatMapLatest(observeLogsByDate)
            .map(::toCalendarLogItems),
    ) { currentToday, currentVisibleMonth, currentSelectedDate, daysWithLogs, selectedLogs ->
        CalendarUiState(
            visibleMonth = currentVisibleMonth,
            selectedDate = currentSelectedDate,
            today = currentToday,
            daysWithLogs = daysWithLogs,
            selectedDateLogs = selectedLogs,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = CalendarUiState(
            visibleMonth = visibleMonth.value,
            selectedDate = selectedDate.value,
            today = today.value,
            daysWithLogs = emptySet(),
            selectedDateLogs = emptyList(),
        ),
    )

    init {
        viewModelScope.launch {
            timeProvider.observeCurrentDate().collect { currentDate ->
                today.value = currentDate
            }
        }
    }

    fun onMonthChange(month: YearMonth) {
        visibleMonth.value = month
        if (YearMonth.from(selectedDate.value) != month) {
            selectedDate.value = month.atDay(selectedDate.value.dayOfMonth.coerceAtMost(month.lengthOfMonth()))
        }
    }

    fun onDateSelected(date: LocalDate) {
        selectedDate.value = date
        visibleMonth.value = YearMonth.from(date)
    }

    fun onDeleteLog(logId: String) {
        viewModelScope.launch {
            deleteLogById(logId)
        }
    }

    private fun toCalendarLogItems(logs: List<BowelLog>): List<CalendarLogEntryUi> {
        return logs
            .sortedByDescending(BowelLog::loggedAtEpochMillis)
            .map { log ->
                CalendarLogEntryUi(
                    id = log.id,
                    timeText = formatter.formatLogTime(log.loggedAtEpochMillis),
                    meridiemText = formatter.formatAmPm(log.loggedAtEpochMillis),
                    dateLabel = formatter.formatDateLabel(log.date),
                )
            }
    }

    companion object {
        fun factory(
            timeProvider: TimeProvider,
            formatter: BowelLogDateTimeFormatter,
            observeLogsByDate: (LocalDate) -> kotlinx.coroutines.flow.Flow<List<BowelLog>>,
            observeDaysWithLogsInMonth: (YearMonth) -> kotlinx.coroutines.flow.Flow<Set<LocalDate>>,
            deleteLogById: suspend (String) -> Unit,
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                CalendarViewModel(
                    timeProvider = timeProvider,
                    formatter = formatter,
                    observeLogsByDate = observeLogsByDate,
                    observeDaysWithLogsInMonth = observeDaysWithLogsInMonth,
                    deleteLogById = deleteLogById,
                )
            }
        }
    }
}
