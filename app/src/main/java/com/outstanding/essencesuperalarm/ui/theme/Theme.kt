package com.outstanding.essencesuperalarm.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class AppPalette(
    val mode: AppThemeMode,
    val isTransparent: Boolean,
    val screenBackground: Color,
    val surface: Color,
    val cardBackground: Color,
    val border: Color,
    val sheetBackground: Color,
    val scrimColor: Color,
)

val DarkAppPalette = AppPalette(
    mode = AppThemeMode.DARK,
    isTransparent = false,
    screenBackground = NothingBlack,
    surface = NothingDarkSurface,
    cardBackground = NothingCardBg,
    border = NothingBorder,
    sheetBackground = NothingDarkSurface,
    scrimColor = Color.Transparent,
)

val TransparentAppPalette = AppPalette(
    mode = AppThemeMode.TRANSPARENT,
    isTransparent = true,
    screenBackground = Color.Transparent,
    surface = Color(0x80121214),
    cardBackground = Color(0x66121214),
    border = Color(0x52FFFFFF),
    sheetBackground = Color(0xD9161618),
    scrimColor = Color.Transparent,
)

val LocalAppPalette = staticCompositionLocalOf { DarkAppPalette }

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
    outline = NothingBorder,
)

private val TransparentColorScheme = DarkColorScheme.copy(
    background = Color.Transparent,
    surface = Color(0x80121214),
    surfaceVariant = Color(0x66121214),
    outline = Color(0x52FFFFFF),
)

@Composable
fun EssenceSuperAlarmTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    content: @Composable () -> Unit,
) {
    val palette = if (themeMode == AppThemeMode.TRANSPARENT) {
        TransparentAppPalette
    } else {
        DarkAppPalette
    }
    val colorScheme = if (themeMode == AppThemeMode.TRANSPARENT) {
        TransparentColorScheme
    } else {
        DarkColorScheme
    }

    CompositionLocalProvider(LocalAppPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}
