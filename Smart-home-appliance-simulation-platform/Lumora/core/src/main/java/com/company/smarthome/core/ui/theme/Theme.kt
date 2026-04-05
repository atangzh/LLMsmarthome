package com.company.smarthome.core.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Light color scheme for Lumora app
 */
private val LightColorScheme = lightColorScheme(
    primary = LumoraPrimaryLight,
    onPrimary = LumoraOnPrimaryLight,
    primaryContainer = LumoraPrimaryContainerLight,
    onPrimaryContainer = LumoraOnPrimaryContainerLight,
    secondary = LumoraSecondaryLight,
    onSecondary = LumoraOnSecondaryLight,
    secondaryContainer = LumoraSecondaryContainerLight,
    onSecondaryContainer = LumoraOnSecondaryContainerLight,
    tertiary = LumoraTertiaryLight,
    onTertiary = LumoraOnTertiaryLight,
    tertiaryContainer = LumoraTertiaryContainerLight,
    onTertiaryContainer = LumoraOnTertiaryContainerLight,
    error = LumoraErrorLight,
    onError = LumoraOnErrorLight,
    errorContainer = LumoraErrorContainerLight,
    onErrorContainer = LumoraOnErrorContainerLight,
    background = LumoraBackgroundLight,
    onBackground = LumoraOnBackgroundLight,
    surface = LumoraSurfaceLight,
    onSurface = LumoraOnSurfaceLight
)

/**
 * Dark color scheme for Lumora app
 */
private val DarkColorScheme = darkColorScheme(
    primary = LumoraPrimaryDark,
    onPrimary = LumoraOnPrimaryDark,
    primaryContainer = LumoraPrimaryContainerDark,
    onPrimaryContainer = LumoraOnPrimaryContainerDark,
    secondary = LumoraSecondaryDark,
    onSecondary = LumoraOnSecondaryDark,
    secondaryContainer = LumoraSecondaryContainerDark,
    onSecondaryContainer = LumoraOnSecondaryContainerDark,
    tertiary = LumoraTertiaryDark,
    onTertiary = LumoraOnTertiaryDark,
    tertiaryContainer = LumoraTertiaryContainerDark,
    onTertiaryContainer = LumoraOnTertiaryContainerDark,
    error = LumoraErrorDark,
    onError = LumoraOnErrorDark,
    errorContainer = LumoraErrorContainerDark,
    onErrorContainer = LumoraOnErrorContainerDark,
    background = LumoraBackgroundDark,
    onBackground = LumoraOnBackgroundDark,
    surface = LumoraSurfaceDark,
    onSurface = LumoraOnSurfaceDark
)

/**
 * Lumora Material Design 3 Theme
 * 
 * Supports:
 * - Light and dark themes
 * - Dynamic color (Android 12+)
 * - System bar color adaptation
 * 
 * Requirements: 20.1, 20.2
 */
@Composable
fun LumoraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = LumoraTypography,
        content = content
    )
}
