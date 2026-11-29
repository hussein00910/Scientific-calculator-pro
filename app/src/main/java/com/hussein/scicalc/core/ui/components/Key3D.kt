package com.hussein.scicalc.core.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import com.hussein.scicalc.core.ui.theme.KeyKind
import com.hussein.scicalc.core.ui.theme.LocalDarkTheme
import com.hussein.scicalc.core.ui.theme.keyColors
import kotlin.math.roundToInt

/** Tunable look of the 3D keys, in one place. */
object Key3DDefaults {
    val Depth: Dp = 6.dp            // height of the side wall
    val Corner: Dp = 18.dp
    val RestShadow: Dp = 10.dp      // shadow when the key is up
    val PressedShadow: Dp = 2.dp    // shadow when the key is down
    const val PressedScale = 0.96f
}

/**
 * A physical-looking calculator key.
 *
 * Layers (bottom to top): a soft drop shadow and a darker "side wall", then the top face
 * with a vertical gradient and a thin light rim. When pressed, the face slides down onto
 * the wall, the key shrinks slightly and the shadow tightens; on release it springs back.
 */
@Composable
fun Key3D(
    kind: KeyKind,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    icon: ImageVector? = null,
    contentDescription: String? = null,
    fontSize: TextUnit = 26.sp,
    depth: Dp = Key3DDefaults.Depth,
    iconSize: Dp = 28.dp,
) {
    val colors = keyColors(kind, LocalDarkTheme.current)
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    val press by animateFloatAsState(
        targetValue = if (isPressed) 1f else 0f,
        // sink fast, come back with a quick slight bounce
        animationSpec = if (isPressed) tween(durationMillis = 50)
        else spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMediumLow * 2f),
        label = "keyPress",
    )
    val haptic = LocalHapticFeedback.current
    val shape = RoundedCornerShape(Key3DDefaults.Corner)

    Box(
        modifier = modifier
            .graphicsLayer {
                val s = 1f - (1f - Key3DDefaults.PressedScale) * press
                scaleX = s
                scaleY = s
            }
            .semantics { if (contentDescription != null) this.contentDescription = contentDescription }
            .clickable(interactionSource = interaction, indication = null, role = Role.Button) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
    ) {
        // Side wall + drop shadow (sits `depth` lower than the face).
        Box(
            Modifier
                .matchParentSize()
                .padding(top = depth)
                .shadow(
                    elevation = lerp(Key3DDefaults.RestShadow, Key3DDefaults.PressedShadow, press),
                    shape = shape,
                    ambientColor = colors.shadow,
                    spotColor = colors.shadow,
                )
                .background(colors.side, shape),
        )
        // Top face: slides down by `depth` when fully pressed.
        Box(
            Modifier
                .matchParentSize()
                .padding(bottom = depth)
                .offset { IntOffset(0, (depth.toPx() * press).roundToInt()) }
                .clip(shape)
                .background(Brush.verticalGradient(listOf(colors.faceTop, colors.faceBottom)))
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(listOf(colors.highlight, Color.Transparent)),
                    shape = shape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            when {
                icon != null -> Icon(icon, contentDescription = null, tint = colors.content, modifier = Modifier.size(iconSize))
                label != null -> Text(label, color = colors.content, fontSize = fontSize, fontWeight = FontWeight.SemiBold, maxLines = 1)
            }
        }
    }
}
