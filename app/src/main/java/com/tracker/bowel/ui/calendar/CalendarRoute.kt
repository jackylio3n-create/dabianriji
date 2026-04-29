package com.tracker.bowel.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.YearMonth

private val PagerAnchorMonth: YearMonth = YearMonth.of(2000, 1)
private const val PagerAnchorPage: Int = Int.MAX_VALUE / 2

@Composable
fun CalendarRoute(
    state: CalendarUiState,
    onMonthChange: (YearMonth) -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    onDeleteLog: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val initialPage = remember(state.visibleMonth) {
        monthToPage(state.visibleMonth)
    }
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { Int.MAX_VALUE },
    )

    LaunchedEffect(state.visibleMonth) {
        val targetPage = monthToPage(state.visibleMonth)
        if (pagerState.currentPage != targetPage) {
            pagerState.animateScrollToPage(targetPage)
        }
    }

    LaunchedEffect(pagerState, state.visibleMonth, state.selectedDate) {
        snapshotFlow { pagerState.settledPage }
            .map(::pageToMonth)
            .distinctUntilChanged()
            .collect { month ->
                if (month != state.visibleMonth) {
                    onMonthChange(month)
                }
                if (state.selectedDate.yearMonth != month) {
                    onDateSelected(month.clampDay(state.selectedDate.dayOfMonth))
                }
            }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(androidx.compose.material3.MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
    ) {
        CalendarHeader(visibleMonth = state.visibleMonth)
        CalendarMonthPager(
            pagerState = pagerState,
            visibleMonth = state.visibleMonth,
            selectedDate = state.selectedDate,
            today = state.today,
            daysWithLogs = state.daysWithLogs,
            onMonthChange = onMonthChange,
            onDateSelected = onDateSelected,
        )
        CalendarDetailsSection(
            selectedDate = state.selectedDate,
            entryCount = state.selectedDateEntryCount,
            logs = state.selectedDateLogs,
            onDeleteLog = onDeleteLog,
        )
        Spacer(modifier = Modifier.height(8.dp))
    }
}

private fun monthToPage(month: YearMonth): Int {
    val monthOffset = java.time.temporal.ChronoUnit.MONTHS.between(
        PagerAnchorMonth.atDay(1),
        month.atDay(1),
    )
    return PagerAnchorPage + monthOffset.toInt()
}

internal fun pageToMonth(page: Int): YearMonth {
    return PagerAnchorMonth.plusMonths((page - PagerAnchorPage).toLong())
}

internal val LocalDate.yearMonth: YearMonth
    get() = YearMonth.from(this)

internal fun YearMonth.clampDay(dayOfMonth: Int): LocalDate {
    return atDay(dayOfMonth.coerceAtMost(lengthOfMonth()))
}
