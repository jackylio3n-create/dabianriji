package com.tracker.bowel.ui.navigation

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tracker.bowel.ui.theme.TrackerInk
import com.tracker.bowel.ui.theme.TrackerOutline
import com.tracker.bowel.ui.theme.TrackerSurface

@Composable
fun TrackerBottomBar(
    currentDestination: AppDestination,
    onDestinationSelected: (AppDestination) -> Unit,
    modifier: Modifier = Modifier,
) {
    NavigationBar(
        modifier = modifier
            .fillMaxWidth()
            .height(82.dp),
        containerColor = TrackerSurface,
        tonalElevation = 0.dp,
    ) {
        AppDestination.entries.forEach { destination ->
            val selected = destination == currentDestination
            NavigationBarItem(
                selected = selected,
                onClick = { onDestinationSelected(destination) },
                icon = {
                    Icon(
                        imageVector = when (destination) {
                            AppDestination.Home -> Icons.Filled.Home
                            AppDestination.Calendar -> Icons.Filled.CalendarToday
                        },
                        contentDescription = destination.label,
                    )
                },
                label = {
                    Text(
                        text = destination.label,
                        fontWeight = FontWeight.Bold,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = TrackerInk,
                    selectedTextColor = TrackerInk,
                    unselectedIconColor = TrackerOutline,
                    unselectedTextColor = TrackerOutline,
                    indicatorColor = TrackerSurface,
                ),
            )
        }
    }
}
