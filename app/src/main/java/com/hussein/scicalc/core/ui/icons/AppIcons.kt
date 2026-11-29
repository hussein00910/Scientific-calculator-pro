package com.hussein.scicalc.core.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Every icon the app uses, kept in this one file.
 *
 * TEMPORARY: the project spec says icons come from the mcp-universal-icons server, which
 * was not connected to the build session. These are hand-drawn placeholders (24x24 line
 * icons) and will be swapped here once that server is available.
 */
object AppIcons {

    /** Backspace: a left-pointing tag with an × inside. */
    val Backspace: ImageVector by lazy {
        ImageVector.Builder("Backspace", 24.dp, 24.dp, 24f, 24f).apply {
            path(
                stroke = SolidColor(Color.Black), strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
            ) {
                moveTo(9f, 5f); lineTo(20f, 5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 21.5f, 6.5f)
                lineTo(21.5f, 17.5f)
                arcTo(1.5f, 1.5f, 0f, false, true, 20f, 19f)
                lineTo(9f, 19f); lineTo(2.5f, 12f); close()
                moveTo(12f, 9f); lineTo(18f, 15f)
                moveTo(18f, 9f); lineTo(12f, 15f)
            }
        }.build()
    }
}
