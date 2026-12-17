package com.outstanding.essencesuperalarm.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = NothingRedAccent,
    onPrimary = NothingTextWhite,
    primaryContainer = NothingRedButton,
    onPrimaryContainer = NothingTextWhite,
    secondary = NothingTextSecondary,
    onSecondary = NothingTextWhite,
    background = NothingBlack,
    onBackground = NothingTextWhite,
    surface = NothingDarkSurface,
    onSurface = NothingTextWhite,
    surfaceVariant = NothingCardBg,
    onSurfaceVariant = NothingTextWhite,
    outline = NothingBorder
)

@Composable
fun EssenceSuperAlarmTheme(
    darkTheme: Boolean = true, // Default to dark futuristic theme matching screenshots
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
