package com.hussein.scicalc.core.ui.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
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

    private fun lineIcon(name: String, autoMirror: Boolean = false, block: PathBuilder.() -> Unit): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f, autoMirror = autoMirror).apply {
            path(
                stroke = SolidColor(Color.Black), strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
                pathBuilder = block,
            )
        }.build()

    /** Backspace: a left-pointing tag with an × inside. */
    val Backspace: ImageVector by lazy {
        lineIcon("Backspace") {
            moveTo(9f, 5f); lineTo(20f, 5f)
            arcTo(1.5f, 1.5f, 0f, false, true, 21.5f, 6.5f)
            lineTo(21.5f, 17.5f)
            arcTo(1.5f, 1.5f, 0f, false, true, 20f, 19f)
            lineTo(9f, 19f); lineTo(2.5f, 12f); close()
            moveTo(12f, 9f); lineTo(18f, 15f)
            moveTo(18f, 9f); lineTo(12f, 15f)
        }
    }

    /** History: a clock face with a circular arrow. */
    val History: ImageVector by lazy {
        lineIcon("History") {
            moveTo(3.5f, 12f)
            arcTo(8.5f, 8.5f, 0f, true, true, 6f, 18f)
            moveTo(3.5f, 12f); lineTo(1.8f, 10f)
            moveTo(3.5f, 12f); lineTo(5.6f, 10.3f)
            moveTo(12f, 7.5f); lineTo(12f, 12f); lineTo(15f, 14f)
        }
    }

    /** Back arrow; mirrored automatically in right-to-left layouts. */
    val Back: ImageVector by lazy {
        lineIcon("Back", autoMirror = true) {
            moveTo(19f, 12f); lineTo(5f, 12f)
            moveTo(11f, 6f); lineTo(5f, 12f); lineTo(11f, 18f)
        }
    }

    /** Trash can. */
    val Delete: ImageVector by lazy {
        lineIcon("Delete") {
            moveTo(4f, 7f); lineTo(20f, 7f)
            moveTo(9f, 7f); lineTo(9f, 4.5f); lineTo(15f, 4.5f); lineTo(15f, 7f)
            moveTo(6f, 7f); lineTo(7f, 20f); lineTo(17f, 20f); lineTo(18f, 7f)
            moveTo(10f, 11f); lineTo(10f, 16.5f)
            moveTo(14f, 11f); lineTo(14f, 16.5f)
        }
    }
}
