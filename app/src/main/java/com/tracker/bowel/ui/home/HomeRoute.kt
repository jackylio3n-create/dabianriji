package com.tracker.bowel.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun HomeRoute(
    viewModel: HomeViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState = viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState.value,
        onLogNowClick = viewModel::onLogNowClick,
        onDeleteLogClick = viewModel::onDeleteLogClick,
        modifier = modifier,
    )
}
