package com.hussein.scicalc.feature.calculator.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import com.hussein.scicalc.core.ui.theme.LocalSurfaces
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hussein.scicalc.R
import com.hussein.scicalc.core.ui.components.Key3D
import com.hussein.scicalc.core.ui.components.Key3DDefaults
import com.hussein.scicalc.core.ui.icons.AppIcons
import com.hussein.scicalc.core.ui.theme.KeyKind
import com.hussein.scicalc.feature.calculator.domain.AngleMode
import com.hussein.scicalc.feature.calculator.domain.CalcKey
import com.hussein.scicalc.feature.calculator.domain.EvalError

// Sizes in one place so they are easy to tune after testing on a phone.
private val KeySpacing = 8.dp
private val MemoryKeyHeight = 40.dp
private val SciKeyHeight = 46.dp
private val MainKeyHeight = 56.dp
private val SmallDepth = 4.dp

@Composable
fun CalculatorRoute(viewModel: CalculatorViewModel, onOpenHistory: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CalculatorScreen(
        state = state,
        onKey = viewModel::onKey,
        onToggleSecond = viewModel::onToggleSecond,
        onOpenHistory = onOpenHistory,
    )
}

@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    onKey: (CalcKey) -> Unit,
    onToggleSecond: () -> Unit,
    onOpenHistory: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        // Maths is always written left-to-right, even inside an Arabic interface.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Display(state, onOpenHistory, Modifier.weight(1f).fillMaxWidth())
            Spacer(Modifier.height(12.dp))
            KeyPanel { Keypad(state, onKey, onToggleSecond) }
        }
    }
}

/** The frame that holds every key, like the body of a real calculator. */
@Composable
private fun KeyPanel(content: @Composable () -> Unit) {
    val surfaces = LocalSurfaces.current
    val shape = RoundedCornerShape(28.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .shadow(6.dp, shape)
            .background(surfaces.panel, shape)
            .border(1.dp, surfaces.panelBorder, shape)
            .padding(10.dp),
    ) { content() }
}

@Composable
private fun Display(state: CalculatorUiState, onOpenHistory: () -> Unit, modifier: Modifier) {
    val expr = state.expression.replace('-', '−')
    val size = when {
        expr.length <= 9 -> 52.sp
        expr.length <= 14 -> 40.sp
        expr.length <= 20 -> 32.sp
        else -> 24.sp
    }
    val dim = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f)
    val surfaces = LocalSurfaces.current
    val shape = RoundedCornerShape(28.dp)
    // A separate, framed screen: soft gradient, thin rim and its own shadow.
    Column(
        modifier
            .shadow(8.dp, shape)
            .background(Brush.verticalGradient(listOf(surfaces.displayTop, surfaces.displayBottom)), shape)
            .border(1.dp, surfaces.displayBorder, shape)
            .padding(start = 20.dp, end = 8.dp, top = 6.dp, bottom = 12.dp),
        horizontalAlignment = Alignment.End,
    ) {
        // Status line: angle unit and memory on the left, history button on the right.
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (state.angleMode == AngleMode.DEG) "DEG" else "RAD",
                fontSize = 13.sp, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            if (state.hasMemory) {
                Spacer(Modifier.size(10.dp))
                Text("M", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onOpenHistory) {
                Icon(AppIcons.History, contentDescription = stringResource(R.string.cd_history), tint = dim)
            }
        }
        Column(Modifier.weight(1f).padding(end = 12.dp), horizontalAlignment = Alignment.End) {
        Spacer(Modifier.weight(1f))
        state.previousExpression?.let {
            Text(text = it.replace('-', '−') + " =", fontSize = 18.sp, color = dim, maxLines = 1)
        }
        Text(
            text = expr.ifEmpty { "0" },
            fontSize = size,
            lineHeight = size * 1.15f,
            fontWeight = if (state.showingResult) FontWeight.Bold else FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            maxLines = 4,
        )
        val secondary = when (state.error) {
            EvalError.DIVISION_BY_ZERO -> stringResource(R.string.error_div_zero)
            EvalError.DOMAIN -> stringResource(R.string.error_domain)
            EvalError.OVERFLOW -> stringResource(R.string.error_overflow)
            EvalError.SYNTAX -> stringResource(R.string.error_generic)
            null -> state.preview?.let { "= ${it.replace('-', '−')}" }
        }
        Box(Modifier.height(32.dp), contentAlignment = Alignment.CenterEnd) {
            if (secondary != null) {
                // Error messages are Arabic, so let them lay out right-to-left.
                CompositionLocalProvider(
                    LocalLayoutDirection provides if (state.error != null) LayoutDirection.Rtl else LayoutDirection.Ltr,
                ) {
                    Text(
                        text = secondary,
                        fontSize = 22.sp,
                        color = if (state.error != null) MaterialTheme.colorScheme.error else dim,
                        maxLines = 1,
                    )
                }
            }
        }
        }
    }
}

@Composable
private fun Keypad(state: CalculatorUiState, onKey: (CalcKey) -> Unit, onToggleSecond: () -> Unit) {
    val second = state.secondActive
    Column(verticalArrangement = Arrangement.spacedBy(KeySpacing)) {
        // Memory
        KeyRow {
            K("MC", KeyKind.Memory, MemoryKeyHeight, 16, cd = stringResource(R.string.cd_mc)) { onKey(CalcKey.MemoryClear) }
            K("MR", KeyKind.Memory, MemoryKeyHeight, 16, cd = stringResource(R.string.cd_mr)) { onKey(CalcKey.MemoryRecall) }
            K("M+", KeyKind.Memory, MemoryKeyHeight, 16, cd = stringResource(R.string.cd_mplus)) { onKey(CalcKey.MemoryAdd) }
            K("M−", KeyKind.Memory, MemoryKeyHeight, 16, cd = stringResource(R.string.cd_mminus)) { onKey(CalcKey.MemorySubtract) }
        }
        // Scientific
        KeyRow {
            K("2nd", if (second) KeyKind.Operator else KeyKind.Toggle, SciKeyHeight, 17,
                cd = stringResource(R.string.cd_second)) { onToggleSecond() }
            K(if (state.angleMode == AngleMode.DEG) "DEG" else "RAD", KeyKind.Toggle, SciKeyHeight, 16,
                cd = stringResource(R.string.cd_angle)) { onKey(CalcKey.ToggleAngle) }
            Fn(if (second) "sin⁻¹" else "sin", if (second) "sin⁻¹(" else "sin(", onKey)
            Fn(if (second) "cos⁻¹" else "cos", if (second) "cos⁻¹(" else "cos(", onKey)
            Fn(if (second) "tan⁻¹" else "tan", if (second) "tan⁻¹(" else "tan(", onKey)
        }
        KeyRow {
            K("xʸ", KeyKind.Scientific, SciKeyHeight, 19) { onKey(CalcKey.Operator('^')) }
            if (second) K("x²", KeyKind.Scientific, SciKeyHeight, 19) { onKey(CalcKey.Square) }
            else Fn("√", "√(", onKey)
            Fn(if (second) "eˣ" else "ln", if (second) "e^(" else "ln(", onKey)
            Fn(if (second) "10ˣ" else "log", if (second) "10^(" else "log(", onKey)
            K("π", KeyKind.Scientific, SciKeyHeight, 20) { onKey(CalcKey.Constant('π')) }
        }
        KeyRow {
            K("(", KeyKind.Function, SciKeyHeight, 20) { onKey(CalcKey.LeftParen) }
            K(")", KeyKind.Function, SciKeyHeight, 20) { onKey(CalcKey.RightParen) }
            K("%", KeyKind.Function, SciKeyHeight, 19) { onKey(CalcKey.Percent) }
            K("e", KeyKind.Scientific, SciKeyHeight, 20) { onKey(CalcKey.Constant('e')) }
            Key3D(
                kind = KeyKind.Clear,
                onClick = { onKey(CalcKey.Backspace) },
                icon = AppIcons.Backspace,
                contentDescription = stringResource(R.string.cd_backspace),
                depth = SmallDepth,
                modifier = Modifier.weight(1f).height(SciKeyHeight),
            )
        }
        // Main keypad
        KeyRow {
            Digits("789", onKey)
            K("÷", KeyKind.Operator) { onKey(CalcKey.Operator('÷')) }
        }
        KeyRow {
            Digits("456", onKey)
            K("×", KeyKind.Operator) { onKey(CalcKey.Operator('×')) }
        }
        KeyRow {
            Digits("123", onKey)
            K("−", KeyKind.Operator) { onKey(CalcKey.Operator('-')) }
        }
        KeyRow {
            K("C", KeyKind.Clear, cd = stringResource(R.string.cd_clear)) { onKey(CalcKey.Clear) }
            K("0", KeyKind.Number) { onKey(CalcKey.Digit('0')) }
            K(".", KeyKind.Number) { onKey(CalcKey.Dot) }
            K("+", KeyKind.Operator) { onKey(CalcKey.Operator('+')) }
        }
        KeyRow {
            K("=", KeyKind.Equals, fontSize = 30) { onKey(CalcKey.Equals) }
        }
    }
}

@Composable
private fun KeyRow(content: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(KeySpacing), content = content)
}

@Composable
private fun RowScope.Digits(chars: String, onKey: (CalcKey) -> Unit) {
    chars.forEach { c -> K(c.toString(), KeyKind.Number) { onKey(CalcKey.Digit(c)) } }
}

/** A scientific function key that inserts [token] (e.g. "sin("). */
@Composable
private fun RowScope.Fn(label: String, token: String, onKey: (CalcKey) -> Unit) {
    K(label, KeyKind.Scientific, SciKeyHeight, if (label.length > 3) 15 else 18) { onKey(CalcKey.Function(token)) }
}

@Composable
private fun RowScope.K(
    label: String,
    kind: KeyKind,
    height: Dp = MainKeyHeight,
    fontSize: Int = 24,
    cd: String? = null,
    onClick: () -> Unit,
) {
    Key3D(
        kind = kind,
        onClick = onClick,
        label = label,
        contentDescription = cd,
        fontSize = fontSize.sp,
        depth = if (height < MainKeyHeight) SmallDepth else Key3DDefaults.Depth,
        modifier = Modifier.weight(1f).height(height),
    )
}
