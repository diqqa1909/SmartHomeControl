package com.example.smarthomecontrol.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Smart Home Control uses a single, intentional dark "control room" palette
 * rather than the light/dark system toggle or Material You dynamic color —
 * device status (ON / OFF / ERROR / DISCONNECTED) needs to read the same way
 * on every phone, so we don't let wallpaper-derived color reassign meaning.
 */
private val SmartHomeColorScheme = darkColorScheme(
    primary = AccentCyan,
    onPrimary = BackgroundDeep,
    primaryContainer = AccentCyanDim,
    onPrimaryContainer = TextPrimary,

    secondary = AccentViolet,
    onSecondary = BackgroundDeep,
    secondaryContainer = AccentVioletDim,
    onSecondaryContainer = TextPrimary,

    tertiary = StatusOnColor,
    onTertiary = BackgroundDeep,
    tertiaryContainer = StatusOnContainer,
    onTertiaryContainer = StatusOnColor,

    error = StatusErrorColor,
    onError = BackgroundDeep,
    errorContainer = StatusErrorContainer,
    onErrorContainer = StatusErrorColor,

    background = BackgroundDeep,
    onBackground = TextPrimary,

    surface = SurfaceBase,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,

    outline = OutlineStrong,
    outlineVariant = OutlineSubtle,

    inverseSurface = TextPrimary,
    inverseOnSurface = BackgroundDeep,
    inversePrimary = AccentCyanDim,

    scrim = Color.Black
)

@Composable
fun SmartHomeControlTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = BackgroundDeep.toArgb()
            window.navigationBarColor = BackgroundDeep.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = SmartHomeColorScheme,
        typography = Typography,
        content = content
    )
}