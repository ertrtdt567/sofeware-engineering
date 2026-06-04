package com.example.chaomufocus.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.chaomufocus.ThemeMode

private val DarkColorScheme = darkColorScheme(
    primary = NightBlueLight,
    onPrimary = NightBackground,
    primaryContainer = NightBlueContainer,
    onPrimaryContainer = NightOnBlueContainer,
    secondary = NightCyan,
    onSecondary = NightBackground,
    secondaryContainer = NightCyanContainer,
    onSecondaryContainer = NightOnBlueContainer,
    tertiary = NightViolet,
    onTertiary = NightBackground,
    tertiaryContainer = NightVioletContainer,
    onTertiaryContainer = NightOnBlueContainer,
    background = NightBackground,
    onBackground = NightOnBlueContainer,
    surface = NightSurface,
    onSurface = NightOnBlueContainer,
    surfaceVariant = NightSurfaceVariant,
    onSurfaceVariant = NightOnBlueContainer,
    outline = NightOutline
)

private val LightColorScheme = lightColorScheme(
    primary = MorningOrange,
    onPrimary = MorningSurface,
    primaryContainer = MorningOrangeContainer,
    onPrimaryContainer = MorningOnOrangeContainer,
    secondary = MorningAmber,
    onSecondary = MorningSurface,
    secondaryContainer = MorningAmberContainer,
    onSecondaryContainer = MorningOnOrangeContainer,
    tertiary = MorningRose,
    onTertiary = MorningSurface,
    tertiaryContainer = MorningRoseContainer,
    onTertiaryContainer = MorningOnOrangeContainer,
    background = MorningBackground,
    onBackground = MorningOnOrangeContainer,
    surface = MorningSurface,
    onSurface = MorningOnOrangeContainer,
    surfaceVariant = MorningSurfaceVariant,
    onSurfaceVariant = MorningOnOrangeContainer,
    outline = MorningOutline
)

@Composable
fun ChaomuFocusTheme(
    themeMode: String = ThemeMode.FollowSystem,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDarkTheme = isSystemInDarkTheme()
    val darkTheme = when (ThemeMode.normalize(themeMode)) {
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
        else -> systemDarkTheme
    }
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
