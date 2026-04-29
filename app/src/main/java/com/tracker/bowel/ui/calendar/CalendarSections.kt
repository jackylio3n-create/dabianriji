package com.tracker.bowel.ui.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.tracker.bowel.ui.theme.TrackerInk
import com.tracker.bowel.ui.theme.TrackerOutline
import com.tracker.bowel.ui.theme.TrackerOutlineVariant
import com.tracker.bowel.ui.theme.TrackerSurface
import com.tracker.bowel.ui.theme.TrackerTextPrimary
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val WeekdayOrder = listOf(
    DayOfWeek.SUNDAY,
    DayOfWeek.MONDAY,
    DayOfWeek.TUESDAY,
    DayOfWeek.WEDNESDAY,
    DayOfWeek.THURSDAY,
    DayOfWeek.FRIDAY,
    DayOfWeek.SATURDAY,
)

private val MonthTitleFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MMM", Locale.getDefault())
private val DetailDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("MMMM d", Locale.getDefault())

@Composable
internal fun CalendarHeader(
    visibleMonth: YearMonth,
    modifier: Modifier = Modifier,
) {
    val monthTitle = remember(visibleMonth) {
        visibleMonth.format(MonthTitleFormatter).uppercase(Locale.getDefault())
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = monthTitle,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Black,
                color = TrackerTextPrimary,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                CalendarHeaderTab(
                    text = "MONTH",
                    selected = true,
                )
                CalendarHeaderTab(
                    text = "YEAR",
                    selected = false,
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(TrackerOutlineVariant),
        )
    }
}

@Composable
private fun CalendarHeaderTab(
    text: String,
    selected: Boolean,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = if (selected) TrackerTextPrimary else TrackerOutline,
        )
        Box(
            modifier = Modifier
                .width(42.dp)
                .height(if (selected) 2.dp else 1.dp)
                .background(if (selected) TrackerInk else Color.Transparent),
        )
    }
}

@Composable
internal fun CalendarMonthPager(
    pagerState: PagerState,
    visibleMonth: YearMonth,
    selectedDate: LocalDate,
    today: LocalDate,
    daysWithLogs: Set<LocalDate>,
    onMonthChange: (YearMonth) -> Unit,
    onDateSelected: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        CalendarWeekdayRow()
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight(),
            beyondViewportPageCount = 1,
            pageSpacing = 20.dp,
        ) { page ->
            val month = pageToMonth(page)
            CalendarMonthGrid(
                month = month,
                selectedDate = selectedDate,
                today = today,
                daysWithLogs = if (month == visibleMonth) daysWithLogs else emptySet(),
                onDateSelected = { date ->
                    if (date.yearMonth != visibleMonth) {
                        onMonthChange(date.yearMonth)
                    }
                    onDateSelected(date)
                },
            )
        }
    }
}

@Composable
private fun CalendarWeekdayRow() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            WeekdayOrder.forEach { day ->
                Text(
                    text = day.name.take(1),
                    modifier = Modifier.widthIn(min = 32.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center,
                    color = TrackerOutline,
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(TrackerOutlineVariant),
        )
    }
}

@Composable
private fun CalendarMonthGrid(
    month: YearMonth,
    selectedDate: LocalDate,
    today: LocalDate,
    daysWithLogs: Set<LocalDate>,
    onDateSelected: (LocalDate) -> Unit,
) {
    val dates = remember(month) { buildCalendarDates(month) }

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val cellSize = maxWidth / 7
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            dates.chunked(7).forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    week.forEach { date ->
                        CalendarDayCell(
                            date = date,
                            month = month,
                            selected = date == selectedDate,
                            isToday = date == today,
                            hasLog = date in daysWithLogs,
                            sizeModifier = Modifier.size(cellSize),
                            onClick = { onDateSelected(date) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    date: LocalDate,
    month: YearMonth,
    selected: Boolean,
    isToday: Boolean,
    hasLog: Boolean,
    sizeModifier: Modifier,
    onClick: () -> Unit,
) {
    val isCurrentMonth = date.yearMonth == month
    val containerColor = when {
        selected -> TrackerInk
        isToday -> TrackerOutlineVariant
        else -> Color.Transparent
    }
    val border = when {
        selected -> null
        isToday -> BorderStroke(1.dp, TrackerInk)
        hasLog -> BorderStroke(1.dp, TrackerInk)
        else -> null
    }
    val textColor = when {
        selected -> TrackerSurface
        isCurrentMonth -> TrackerTextPrimary
        else -> TrackerOutline
    }
    val fontWeight = when {
        selected || isToday || hasLog -> FontWeight.Bold
        else -> FontWeight.Medium
    }

    Box(
        modifier = sizeModifier,
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(containerColor, CircleShape)
                .then(
                    if (border != null) {
                        Modifier.border(border = border, shape = CircleShape)
                    } else {
                        Modifier
                    },
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick,
                ),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text = date.dayOfMonth.toString(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = textColor,
                    fontWeight = fontWeight,
                    textAlign = TextAlign.Center,
                ),
            )
        }
    }
}

@Composable
internal fun CalendarDetailsSection(
    selectedDate: LocalDate,
    entryCount: Int,
    logs: List<CalendarLogEntryUi>,
    onDeleteLog: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val locale = Locale.getDefault()
    val detailTitle = remember(selectedDate) {
        selectedDate.format(DetailDateFormatter).uppercase(locale)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = detailTitle,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                color = TrackerTextPrimary,
            )
            Text(
                text = entryCountLabel(entryCount),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = TrackerOutline,
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(TrackerInk),
        )
        if (logs.isEmpty()) {
            CalendarEmptyState(entryCount = entryCount)
        } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                logs.forEach { log ->
                    CalendarLogRow(
                        log = log,
                        onDeleteLog = { onDeleteLog(log.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarLogRow(
    log: CalendarLogEntryUi,
    onDeleteLog: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = log.timeText,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Black,
                color = TrackerTextPrimary,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = log.meridiemText,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = TrackerOutline,
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = log.dateLabel.uppercase(Locale.getDefault()),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = TrackerOutline,
            )
            TextButton(
                onClick = onDeleteLog,
                contentPadding = PaddingValues(0.dp),
            ) {
                Text(
                    text = "DELETE",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = TrackerTextPrimary,
                )
            }
        }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(TrackerOutlineVariant),
    )
}

@Composable
private fun CalendarEmptyState(entryCount: Int) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = "No entries for this day",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = TrackerTextPrimary,
        )
        Text(
            text = "${entryCount} Entries",
            style = MaterialTheme.typography.bodyMedium,
            color = TrackerOutline,
        )
    }
}

private fun buildCalendarDates(month: YearMonth): List<LocalDate> {
    val firstDay = month.atDay(1)
    val startOffset = firstDay.dayOfWeek.value % 7
    val startDate = firstDay.minusDays(startOffset.toLong())

    val lastDay = month.atEndOfMonth()
    val endOffset = 6 - (lastDay.dayOfWeek.value % 7)
    val endDate = lastDay.plusDays(endOffset.toLong())

    val dates = mutableListOf<LocalDate>()
    var cursor = startDate
    while (!cursor.isAfter(endDate)) {
        dates += cursor
        cursor = cursor.plusDays(1)
    }
    return dates
}

private fun entryCountLabel(count: Int): String {
    return if (count == 1) {
        "1 Entry"
    } else {
        "$count Entries"
    }
}
