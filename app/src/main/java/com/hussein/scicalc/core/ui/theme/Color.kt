package com.hussein.scicalc.core.ui.theme

import androidx.compose.ui.graphics.Color

// Temporary palette in the style of a classic scientific calculator; the user will tune
// it after testing on a real phone. Every colour used by the app lives in this file.

val BrandBlue = Color(0xFF4A6FD6)
val BrandOrange = Color(0xFFF2722A)

// App surfaces (behind the calculator body, and the history screen)
val LightBackground = Color(0xFFE4E6EA)
val LightOnBackground = Color(0xFF1E2430)
val LightDisplay = Color(0xFFF8F9FC)
val DarkBackground = Color(0xFF0D0E10)
val DarkOnBackground = Color(0xFFF1F3F7)
val DarkDisplay = Color(0xFF1D2027)

/** Colours of the calculator body, its LCD screen, and the history cards. */
data class SurfaceColors(
    val bodyTop: Color,
    val bodyBottom: Color,
    val bodyBorder: Color,
    /** Second-function labels printed above the keys. */
    val secondLabel: Color,
    val lcdTop: Color,
    val lcdBottom: Color,
    val lcdFrame: Color,
    val lcdText: Color,
    val lcdDim: Color,
    val panel: Color,
    val panelBorder: Color,
)

// The LCD looks the same in both modes, like a real calculator screen.
private val LcdTop = Color(0xFFCBD5C1)
private val LcdBottom = Color(0xFFB4BFA8)
private val LcdText = Color(0xFF1B2016)
private val LcdDim = Color(0xFF4E5746)

/** Light mode: a silver body. */
val LightSurfaces = SurfaceColors(
    bodyTop = Color(0xFFDDE0E5),
    bodyBottom = Color(0xFFBEC3CB),
    bodyBorder = Color(0xFFA7ADB7),
    secondLabel = Color(0xFFC25400),
    lcdTop = LcdTop, lcdBottom = LcdBottom, lcdFrame = Color(0xFF6E7480),
    lcdText = LcdText, lcdDim = LcdDim,
    panel = Color(0xFFF2F4F7),
    panelBorder = Color(0xFFD3D8E0),
)

/** Dark mode: a black body. */
val DarkSurfaces = SurfaceColors(
    bodyTop = Color(0xFF2C2E33),
    bodyBottom = Color(0xFF17181B),
    bodyBorder = Color(0xFF3A3D44),
    secondLabel = Color(0xFFF2A33A),
    lcdTop = LcdTop, lcdBottom = LcdBottom, lcdFrame = Color(0xFF0B0C0E),
    lcdText = LcdText, lcdDim = LcdDim,
    panel = Color(0xFF1B1E24),
    panelBorder = Color(0xFF2A2F38),
)

/** Colours of one 3D key: gradient on the top face, side wall, label, shadow. */
data class KeyColors(
    val faceTop: Color,
    val faceBottom: Color,
    val side: Color,
    val content: Color,
    val shadow: Color,
    val highlight: Color,
)

/**
 * Visual family of a key.
 * Black: digits, operators and functions. Blue: 2nd / DEG. Orange: DEL / AC.
 */
enum class KeyKind { Function, Number, Blue, Orange }

/** Keys keep the same colours in light and dark mode, as on a real calculator. */
@Suppress("UNUSED_PARAMETER")
fun keyColors(kind: KeyKind, dark: Boolean): KeyColors = when (kind) {
    KeyKind.Function -> KeyColors(
        Color(0xFF45474D), Color(0xFF26272B), Color(0xFF0A0A0C), Color(0xFFF4F5F7),
        Color.Black, Color.White.copy(alpha = 0.22f),
    )
    KeyKind.Number -> KeyColors(
        Color(0xFF3E4046), Color(0xFF1E1F23), Color(0xFF060607), Color.White,
        Color.Black, Color.White.copy(alpha = 0.20f),
    )
    KeyKind.Blue -> KeyColors(
        Color(0xFF7D9BEE), BrandBlue, Color(0xFF2A479A), Color.White,
        Color(0xFF0F1B3D), Color.White.copy(alpha = 0.40f),
    )
    KeyKind.Orange -> KeyColors(
        Color(0xFFFFA25E), BrandOrange, Color(0xFFA2440F), Color.White,
        Color(0xFF3D1704), Color.White.copy(alpha = 0.40f),
    )
}
