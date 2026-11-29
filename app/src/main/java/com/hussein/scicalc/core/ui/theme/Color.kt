package com.hussein.scicalc.core.ui.theme

import androidx.compose.ui.graphics.Color

// Temporary palette: the user will tune these after testing on a real phone.
// Every colour used by the app lives in this file.

val BrandBlue = Color(0xFF2B5CE6)
val BrandOrange = Color(0xFFFF7A1F)

// App surfaces
val LightBackground = Color(0xFFEEF1F6)
val LightOnBackground = Color(0xFF1E2430)
val LightDisplay = Color(0xFFF8F9FC)
val DarkBackground = Color(0xFF15171C)
val DarkOnBackground = Color(0xFFF1F3F7)
val DarkDisplay = Color(0xFF1D2027)

/** Colours of the result screen and of the panel that frames the keys. */
data class SurfaceColors(
    val displayTop: Color,
    val displayBottom: Color,
    val displayBorder: Color,
    val panel: Color,
    val panelBorder: Color,
)

val LightSurfaces = SurfaceColors(
    displayTop = Color(0xFFFFFFFF),
    displayBottom = Color(0xFFF1F4F9),
    displayBorder = Color(0xFFD5DBE5),
    panel = Color(0xFFE2E7EF),
    panelBorder = Color(0xFFCDD4DF),
)

val DarkSurfaces = SurfaceColors(
    displayTop = Color(0xFF252A33),
    displayBottom = Color(0xFF1B1F26),
    displayBorder = Color(0xFF323844),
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

/** Visual family of a key. Each family has its own colour in light and dark mode. */
enum class KeyKind { Number, Operator, Function, Scientific, Memory, Toggle, Equals, Clear }

fun keyColors(kind: KeyKind, dark: Boolean): KeyColors = if (dark) darkKeys(kind) else lightKeys(kind)

private fun lightKeys(kind: KeyKind): KeyColors {
    val shadow = Color(0xFF3A4A66)
    val hl = Color.White.copy(alpha = 0.7f)
    return when (kind) {
        KeyKind.Number -> KeyColors(Color(0xFFFFFFFF), Color(0xFFE6EAF0), Color(0xFFC3CAD6), Color(0xFF1E2430), shadow, hl)
        KeyKind.Operator -> KeyColors(Color(0xFFE6EEFF), Color(0xFFCBDAFE), Color(0xFF9DB4EE), BrandBlue, shadow, hl)
        KeyKind.Function -> KeyColors(Color(0xFFF4F2FB), Color(0xFFE2DEF2), Color(0xFFBDB6D9), Color(0xFF5A4B8F), shadow, hl)
        KeyKind.Scientific -> KeyColors(Color(0xFFE9F6F4), Color(0xFFD3ECE8), Color(0xFFA3CDC6), Color(0xFF0F6E62), shadow, hl)
        KeyKind.Memory -> KeyColors(Color(0xFFFFF6E0), Color(0xFFFCE8B8), Color(0xFFE2C680), Color(0xFF8A6100), shadow, hl)
        KeyKind.Toggle -> KeyColors(Color(0xFFE9ECF2), Color(0xFFD6DBE5), Color(0xFFAEB6C6), Color(0xFF3A4458), shadow, hl)
        KeyKind.Equals -> KeyColors(Color(0xFFFFA45C), BrandOrange, Color(0xFFC75A0C), Color.White, Color(0xFF7A3200), Color.White.copy(alpha = 0.45f))
        KeyKind.Clear -> KeyColors(Color(0xFFFFE6E3), Color(0xFFFFC9C4), Color(0xFFE3958D), Color(0xFFC62828), shadow, hl)
    }
}

private fun darkKeys(kind: KeyKind): KeyColors {
    val shadow = Color.Black
    val hl = Color.White.copy(alpha = 0.12f)
    return when (kind) {
        KeyKind.Number -> KeyColors(Color(0xFF3A3F4B), Color(0xFF2C303A), Color(0xFF16181E), Color(0xFFF1F3F7), shadow, hl)
        KeyKind.Operator -> KeyColors(Color(0xFF34509A), Color(0xFF263E7A), Color(0xFF101C3A), Color(0xFFD6E3FF), shadow, hl)
        KeyKind.Function -> KeyColors(Color(0xFF433A5E), Color(0xFF332C4A), Color(0xFF17131F), Color(0xFFDCD3FF), shadow, hl)
        KeyKind.Scientific -> KeyColors(Color(0xFF1F4A47), Color(0xFF173A38), Color(0xFF081716), Color(0xFFA8EDE2), shadow, hl)
        KeyKind.Memory -> KeyColors(Color(0xFF4A3F1F), Color(0xFF3A3117), Color(0xFF161207), Color(0xFFFFDE8A), shadow, hl)
        KeyKind.Toggle -> KeyColors(Color(0xFF30343E), Color(0xFF262A32), Color(0xFF101216), Color(0xFFC9D0DD), shadow, hl)
        KeyKind.Equals -> KeyColors(Color(0xFFFF9A4A), Color(0xFFF06A10), Color(0xFF7A3200), Color.White, shadow, Color.White.copy(alpha = 0.3f))
        KeyKind.Clear -> KeyColors(Color(0xFF5E2C2C), Color(0xFF4A2121), Color(0xFF1E0D0D), Color(0xFFFFB4AB), shadow, hl)
    }
}
