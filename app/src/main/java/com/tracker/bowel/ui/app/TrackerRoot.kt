package com.tracker.bowel.ui.app

import android.content.Context
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tracker.bowel.data.TrackerDataModule
import com.tracker.bowel.domain.model.BowelLog
import com.tracker.bowel.ui.calendar.CalendarRoute
import com.tracker.bowel.ui.calendar.CalendarViewModel
import com.tracker.bowel.ui.home.HomeLog
import com.tracker.bowel.ui.home.HomeRoute
import com.tracker.bowel.ui.home.HomeViewModel
import com.tracker.bowel.ui.navigation.AppDestination
import com.tracker.bowel.ui.navigation.TrackerBottomBar
import kotlinx.coroutines.flow.map

@Composable
fun TrackerRoot(
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current.applicationContext
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = AppDestination.entries.firstOrNull { destination ->
        destination.route == backStackEntry?.destination?.route
    } ?: AppDestination.Home

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            TrackerBottomBar(
                currentDestination = currentDestination,
                onDestinationSelected = { destination ->
                    navController.navigate(destination.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
            )
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.Home.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(PaddingValues(bottom = innerPadding.calculateBottomPadding())),
        ) {
            composable(AppDestination.Home.route) {
                val homeViewModel: HomeViewModel = viewModel(
                    factory = homeViewModelFactory(context),
                )
                HomeRoute(
                    viewModel = homeViewModel,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            composable(AppDestination.Calendar.route) {
                val calendarViewModel: CalendarViewModel = viewModel(
                    factory = calendarViewModelFactory(context),
                )
                val uiState by calendarViewModel.uiState.collectAsStateWithLifecycle()
                CalendarRoute(
                    state = uiState,
                    onMonthChange = calendarViewModel::onMonthChange,
                    onDateSelected = calendarViewModel::onDateSelected,
                    onDeleteLog = calendarViewModel::onDeleteLog,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
    }
}

private fun homeViewModelFactory(context: Context) = HomeViewModel.factory(
    observeLogsForDate = { date ->
        TrackerDataModule.observeLogsByDateUseCase(context)(date)
            .map { logs -> logs.map { log -> log.toHomeLog() } }
    },
    createLogNow = {
        TrackerDataModule.addBowelLogUseCase(context)()
    },
    deleteLogById = { id ->
        TrackerDataModule.deleteBowelLogUseCase(context)(id)
    },
)

private fun calendarViewModelFactory(context: Context) = CalendarViewModel.factory(
    timeProvider = TrackerDataModule.timeProvider,
    formatter = TrackerDataModule.formatter,
    observeLogsByDate = { date ->
        TrackerDataModule.observeLogsByDateUseCase(context)(date)
    },
    observeDaysWithLogsInMonth = { month ->
        TrackerDataModule.observeDaysWithLogsInMonthUseCase(context)(month)
    },
    deleteLogById = { id ->
        TrackerDataModule.deleteBowelLogUseCase(context)(id)
    },
)

private fun BowelLog.toHomeLog(): HomeLog = HomeLog(
    id = id,
    loggedAtEpochMillis = loggedAtEpochMillis,
)
