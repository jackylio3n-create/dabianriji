package com.tracker.bowel.ui.navigation

enum class AppDestination(
    val route: String,
    val label: String,
) {
    Home(route = "home", label = "HOME"),
    Calendar(route = "calendar", label = "CALENDAR"),
}
