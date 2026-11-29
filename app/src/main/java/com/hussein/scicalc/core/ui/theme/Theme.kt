package com.hussein.scicalc.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val LightScheme = lightColorScheme(
    primary = BrandBlue,
    secondary = BrandOrange,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightDisplay,
    onSurface = LightOnBackground,
    error = Color(0xFFC62828),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF9DB8FF),
    secondary = BrandOrange,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkDisplay,
    onSurface = DarkOnBackground,
    error = Color(0xFFFFB4AB),
)

/** True when the dark palette is active; read by the 3D keys. */
val LocalDarkTheme = staticCompositionLocalOf { false }

/** Display and key-panel colours for the active mode. */
val LocalSurfaces = staticCompositionLocalOf { LightSurfaces }

/** Light or dark follows the phone's system setting. */
@Composable
fun SciCalcTheme(darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalDarkTheme provides darkTheme,
        LocalSurfaces provides if (darkTheme) DarkSurfaces else LightSurfaces,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = AppTypography,
            content = content,
        )
    }
}
