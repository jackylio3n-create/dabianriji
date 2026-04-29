package com.tracker.bowel.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModel(
    private val observeLogsForDate: (LocalDate) -> Flow<List<HomeLog>>,
    private val createLogNow: suspend () -> Unit,
    private val deleteLogById: suspend (String) -> Unit,
    private val clock: Clock = Clock.systemDefaultZone(),
    private val locale: Locale = Locale.getDefault(),
) : ViewModel() {

    private val now = MutableStateFlow(ZonedDateTime.now(clock))
    private val isLogging = MutableStateFlow(false)
    private val showSuccessFeedback = MutableStateFlow(false)

    private var lastLoggedAt: Instant? = null
    private var feedbackResetJob: Job? = null

    private val timeFormatter = DateTimeFormatter.ofPattern("HH:mm", locale)
    private val dateFormatter = DateTimeFormatter.ofPattern("EEEE, MMM d", locale)
    private val shortDateFormatter = DateTimeFormatter.ofPattern("MMM d", locale)

    val uiState = combine(
        now,
        now
            .map { it.toLocalDate() }
            .distinctUntilChanged()
            .flatMapLatest { date -> observeLogsForDate(date) }
            .map(::toHomeLogItems),
        isLogging,
        showSuccessFeedback,
    ) { currentNow, todayLogs, currentlyLogging, successFeedbackVisible ->
        HomeUiState(
            currentTimeText = currentNow.format(timeFormatter),
            currentDateText = currentNow.format(dateFormatter).uppercase(locale),
            todayLogs = todayLogs,
            isLogging = currentlyLogging,
            showSuccessFeedback = successFeedbackVisible,
            isEmpty = todayLogs.isEmpty(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = HomeUiState(
            currentTimeText = ZonedDateTime.now(clock).format(timeFormatter),
            currentDateText = ZonedDateTime.now(clock).format(dateFormatter).uppercase(locale),
        ),
    )

    init {
        viewModelScope.launch {
            runClock()
        }
    }

    fun onLogNowClick() {
        if (isLogging.value) {
            return
        }

        val requestTime = Instant.now(clock)
        if (lastLoggedAt != null && Duration.between(lastLoggedAt, requestTime) < MIN_REPEAT_INTERVAL) {
            return
        }

        viewModelScope.launch {
            isLogging.value = true
            try {
                createLogNow()
                lastLoggedAt = requestTime
                presentSuccessFeedback()
                now.value = ZonedDateTime.now(clock)
            } finally {
                isLogging.value = false
            }
        }
    }

    fun onDeleteLogClick(logId: String) {
        viewModelScope.launch {
            deleteLogById(logId)
        }
    }

    private suspend fun runClock() {
        while (currentCoroutineContext().isActive) {
            val currentNow = ZonedDateTime.now(clock)
            now.value = currentNow

            val nextMinute = currentNow
                .truncatedTo(ChronoUnit.MINUTES)
                .plusMinutes(1)

            val delayMillis = Duration.between(currentNow, nextMinute)
                .toMillis()
                .coerceAtLeast(250L)

            delay(delayMillis)
        }
    }

    private fun toHomeLogItems(logs: List<HomeLog>): List<HomeLogItemUi> {
        val today = now.value.toLocalDate()
        val zoneId = clock.zone

        return logs
            .sortedByDescending(HomeLog::loggedAtEpochMillis)
            .map { log ->
                val loggedAt = Instant.ofEpochMilli(log.loggedAtEpochMillis).atZone(zoneId)
                HomeLogItemUi(
                    id = log.id,
                    timeText = loggedAt.format(timeFormatter),
                    relativeDateText = loggedAt.toRelativeDateText(today),
                )
            }
    }

    private fun ZonedDateTime.toRelativeDateText(today: LocalDate): String {
        return if (toLocalDate() == today) {
            "Today"
        } else {
            format(shortDateFormatter)
        }
    }

    private fun presentSuccessFeedback() {
        showSuccessFeedback.value = true
        feedbackResetJob?.cancel()
        feedbackResetJob = viewModelScope.launch {
            delay(SUCCESS_FEEDBACK_DURATION_MILLIS)
            showSuccessFeedback.value = false
        }
    }

    companion object {
        private val MIN_REPEAT_INTERVAL: Duration = Duration.ofSeconds(1)
        private const val SUCCESS_FEEDBACK_DURATION_MILLIS = 1_600L

        fun factory(
            observeLogsForDate: (LocalDate) -> Flow<List<HomeLog>>,
            createLogNow: suspend () -> Unit,
            deleteLogById: suspend (String) -> Unit,
            clock: Clock = Clock.systemDefaultZone(),
            locale: Locale = Locale.getDefault(),
        ): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                HomeViewModel(
                    observeLogsForDate = observeLogsForDate,
                    createLogNow = createLogNow,
                    deleteLogById = deleteLogById,
                    clock = clock,
                    locale = locale,
                )
            }
        }
    }
}
