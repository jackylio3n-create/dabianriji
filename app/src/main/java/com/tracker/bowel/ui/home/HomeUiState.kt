package com.tracker.bowel.ui.home

data class HomeUiState(
    val currentTimeText: String = "",
    val currentDateText: String = "",
    val todayLogs: List<HomeLogItemUi> = emptyList(),
    val isLogging: Boolean = false,
    val showSuccessFeedback: Boolean = false,
    val isEmpty: Boolean = true,
)
