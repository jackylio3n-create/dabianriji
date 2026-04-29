package com.tracker.bowel.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = TrackerInk,
    background = TrackerBackground,
    surface = TrackerBackground,
    onPrimary = TrackerSurface,
    onBackground = TrackerTextPrimary,
    onSurface = TrackerTextPrimary,
    outline = TrackerOutline,
    outlineVariant = TrackerOutlineVariant,
)

private val DarkColors = darkColorScheme(
    primary = TrackerInk,
    background = TrackerBackground,
    surface = TrackerBackground,
    onPrimary = TrackerSurface,
    onBackground = TrackerTextPrimary,
    onSurface = TrackerTextPrimary,
    outline = TrackerOutline,
    outlineVariant = TrackerOutlineVariant,
)

@Composable
fun TrackerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = TrackerTypography,
        content = content,
    )
}
