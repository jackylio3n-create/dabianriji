package com.tracker.bowel.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.PaddingValues

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onLogNowClick: () -> Unit,
    onDeleteLogClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 28.dp),
    ) {
        HomeHeader()

        Spacer(modifier = Modifier.height(54.dp))

        CurrentTimeBlock(
            currentTimeText = uiState.currentTimeText,
            currentDateText = uiState.currentDateText,
        )

        Spacer(modifier = Modifier.height(40.dp))

        LogNowSection(
            isLogging = uiState.isLogging,
            showSuccessFeedback = uiState.showSuccessFeedback,
            onLogNowClick = onLogNowClick,
        )

        Spacer(modifier = Modifier.height(44.dp))

        TodayLogsSection(
            todayLogs = uiState.todayLogs,
            isEmpty = uiState.isEmpty,
            onDeleteLogClick = onDeleteLogClick,
        )
    }
}

@Composable
private fun HomeHeader() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "\uD83D\uDCA9",
            fontSize = 26.sp,
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = "TRACKER",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 0.2.sp,
            ),
        )
    }
}

@Composable
private fun CurrentTimeBlock(
    currentTimeText: String,
    currentDateText: String,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = currentTimeText,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.displayLarge.copy(
                fontSize = 56.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1.5).sp,
                lineHeight = 56.sp,
            ),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = currentDateText,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelLarge.copy(
                color = MaterialTheme.colorScheme.outline,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp,
            ),
        )
    }
}

@Composable
private fun LogNowSection(
    isLogging: Boolean,
    showSuccessFeedback: Boolean,
    onLogNowClick: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "\uD83D\uDCA9",
            fontSize = 144.sp,
            lineHeight = 144.sp,
        )

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onLogNowClick,
            enabled = !isLogging,
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                disabledContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f),
                disabledContentColor = Color.White,
            ),
            elevation = ButtonDefaults.buttonElevation(
                defaultElevation = 0.dp,
                pressedElevation = 0.dp,
                focusedElevation = 0.dp,
                hoveredElevation = 0.dp,
                disabledElevation = 0.dp,
            ),
            contentPadding = PaddingValues(
                horizontal = 42.dp,
                vertical = 22.dp,
            ),
        ) {
            Text(
                text = when {
                    isLogging -> "SAVING..."
                    showSuccessFeedback -> "LOGGED"
                    else -> "LOG NOW"
                },
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.4.sp,
                ),
            )
        }

        AnimatedVisibility(
            visible = showSuccessFeedback,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            Text(
                text = "Saved to today's log",
                modifier = Modifier.padding(top = 14.dp),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.outline,
                    fontWeight = FontWeight.Medium,
                ),
            )
        }
    }
}

@Composable
private fun TodayLogsSection(
    todayLogs: List<HomeLogItemUi>,
    isEmpty: Boolean,
    onDeleteLogClick: (String) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
    ) {
        HorizontalDivider(
            color = MaterialTheme.colorScheme.outlineVariant,
            thickness = 1.dp,
        )
        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "TODAY'S LOGS",
            style = MaterialTheme.typography.labelMedium.copy(
                color = MaterialTheme.colorScheme.outline,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
            ),
        )
        Spacer(modifier = Modifier.height(20.dp))

        if (isEmpty) {
            EmptyTodayLogsState()
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                todayLogs.forEach { log ->
                    HomeLogRow(
                        log = log,
                        onDeleteLogClick = onDeleteLogClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyTodayLogsState() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(28.dp),
            )
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = "No logs for today yet",
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
            ),
        )
        Text(
            text = "Tap LOG NOW to create your first record for today.",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.outline,
            ),
        )
    }
}

@Composable
private fun HomeLogRow(
    log: HomeLogItemUi,
    onDeleteLogClick: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Schedule,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = MaterialTheme.colorScheme.outline,
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Text(
            text = log.timeText,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Black,
            ),
        )

        Text(
            text = log.relativeDateText,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.outline,
            ),
        )

        IconButton(
            onClick = { onDeleteLogClick(log.id) },
        ) {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = "Delete log",
                tint = MaterialTheme.colorScheme.outline,
            )
        }
    }
}
