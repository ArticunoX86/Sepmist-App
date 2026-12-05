package com.sepmist.app.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = PrimaryNavy,
    onPrimary = SurfaceLight,
    primaryContainer = PrimaryNavyLight,
    onPrimaryContainer = SurfaceLight,
    secondary = SecondarySlate,
    onSecondary = SurfaceLight,
    secondaryContainer = SurfaceVariantLight,
    onSecondaryContainer = PrimaryText,
    tertiary = AccentBlue,
    onTertiary = SurfaceLight,
    background = BackgroundLight,
    onBackground = PrimaryText,
    surface = SurfaceLight,
    onSurface = PrimaryText,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = SecondaryText,
    outline = BorderStroke,
    outlineVariant = BorderSubtle,
    error = ErrorRed,
    onError = SurfaceLight
)

private val DarkColorScheme = darkColorScheme(
    primary = AccentBlueLight,
    onPrimary = PrimaryNavyDark,
    primaryContainer = PrimaryNavy,
    onPrimaryContainer = SurfaceLight,
    secondary = SecondarySlateLight,
    onSecondary = PrimaryNavyDark,
    background = PrimaryNavyDark,
    onBackground = SurfaceLight,
    surface = PrimaryNavy,
    onSurface = SurfaceLight,
    surfaceVariant = SecondarySlate,
    onSurfaceVariant = BackgroundLight,
    outline = SecondarySlate,
    error = ErrorRed
)

@Composable
fun SepMistTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as Activity
            val window = activity.window
            @Suppress("DEPRECATION")
            window.statusBarColor = colorScheme.primary.toArgb()
            @Suppress("DEPRECATION")
            window.navigationBarColor = colorScheme.surface.toArgb()
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
