package com.hussein.scicalc.feature.calculator.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hussein.scicalc.R
import com.hussein.scicalc.core.ui.components.Key3D
import com.hussein.scicalc.core.ui.icons.AppIcons
import com.hussein.scicalc.core.ui.theme.KeyKind
import com.hussein.scicalc.core.ui.theme.LocalSurfaces
import com.hussein.scicalc.feature.calculator.domain.AngleMode
import com.hussein.scicalc.feature.calculator.domain.CalcKey
import com.hussein.scicalc.feature.calculator.domain.EvalError

// Sizes in one place so they are easy to tune after testing on a phone.
private val FunctionKeyHeight = 36.dp
private val SecondLabelHeight = 15.dp
private val NumberKeyHeight = 50.dp
private val FunctionSpacing = 7.dp
private val NumberSpacing = 10.dp
private val SmallDepth = 4.dp
private val NumberDepth = 5.dp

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

/** Classic scientific-calculator look: one body, an LCD screen, small function keys, big number keys. */
@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    onKey: (CalcKey) -> Unit,
    onToggleSecond: () -> Unit,
    onOpenHistory: () -> Unit,
) {
    val surfaces = LocalSurfaces.current
    val bodyShape = RoundedCornerShape(36.dp)
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(8.dp),
    ) {
        // Maths is always written left-to-right, even inside an Arabic interface.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                Modifier
                    .fillMaxSize()
                    .shadow(12.dp, bodyShape)
                    .background(Brush.verticalGradient(listOf(surfaces.bodyTop, surfaces.bodyBottom)), bodyShape)
                    .border(1.dp, surfaces.bodyBorder, bodyShape)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
            ) {
                Header(onOpenHistory)
                Spacer(Modifier.height(8.dp))
                Lcd(state, Modifier.weight(1f).fillMaxWidth())
                Spacer(Modifier.height(14.dp))
                FunctionKeys(state, onKey, onToggleSecond)
                Spacer(Modifier.height(14.dp))
                NumberKeys(onKey)
            }
        }
    }
}

/** Top strip of the body: the history button sits where a solar panel would be. */
@Composable
private fun Header(onOpenHistory: () -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Key3D(
            kind = KeyKind.Function,
            onClick = onOpenHistory,
            icon = AppIcons.History,
            iconSize = 20.dp,
            contentDescription = stringResource(R.string.cd_history),
            depth = SmallDepth,
            modifier = Modifier.width(64.dp).height(34.dp),
        )
    }
}

/** Grey-green LCD in a dark frame: expression top-left, result bottom-right. */
@Composable
private fun Lcd(state: CalculatorUiState, modifier: Modifier) {
    val s = LocalSurfaces.current
    val expr = state.expression.replace('-', '−')
    val top: String
    val bottom: String
    val bottomIsResult: Boolean
    if (state.showingResult) {
        top = state.previousExpression?.replace('-', '−').orEmpty()
        bottom = expr
        bottomIsResult = true
    } else {
        top = expr
        bottom = state.preview?.replace('-', '−') ?: if (expr.isEmpty()) "0" else ""
        bottomIsResult = false
    }
    // The longest possible result ("-1.23456789012E-300", 19 chars) still fits at 22sp.
    val bottomSize = when {
        bottom.length <= 10 -> 44.sp
        bottom.length <= 14 -> 34.sp
        bottom.length <= 17 -> 28.sp
        else -> 22.sp
    }
    // Always keep the end of a long expression visible: that is what was just typed.
    val shownTop = if (top.length > 66) "…" + top.takeLast(65) else top
    val topSize = when {
        shownTop.length <= 22 -> 22.sp
        shownTop.length <= 44 -> 17.sp
        else -> 14.sp
    }
    Box(
        modifier
            .background(s.lcdFrame, RoundedCornerShape(16.dp))
            .padding(7.dp),
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(s.lcdTop, s.lcdBottom)), RoundedCornerShape(10.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp),
        ) {
            // Status indicators, like the small symbols on a real LCD.
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Indicator("2nd", state.secondActive)
                Indicator(if (state.angleMode == AngleMode.DEG) "DEG" else "RAD", true)
                Indicator("M", state.hasMemory)
            }
            Text(
                text = shownTop,
                color = s.lcdText,
                fontSize = topSize,
                lineHeight = topSize * 1.2f,
                maxLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.weight(1f))
            val error = when (state.error) {
                EvalError.DIVISION_BY_ZERO -> stringResource(R.string.error_div_zero)
                EvalError.DOMAIN -> stringResource(R.string.error_domain)
                EvalError.OVERFLOW -> stringResource(R.string.error_overflow)
                EvalError.SYNTAX -> stringResource(R.string.error_generic)
                null -> null
            }
            if (error != null) {
                // Arabic message: right-to-left.
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    Text(error, color = s.lcdText, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth())
                }
            } else {
                Text(
                    text = bottom,
                    color = if (bottomIsResult || bottom == "0") s.lcdText else s.lcdDim,
                    fontSize = bottomSize,
                    lineHeight = bottomSize * 1.1f,
                    fontWeight = if (bottomIsResult) FontWeight.Bold else FontWeight.Medium,
                    textAlign = TextAlign.End,
                    maxLines = 1,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun Indicator(text: String, on: Boolean) {
    val s = LocalSurfaces.current
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = if (on) s.lcdText else s.lcdText.copy(alpha = 0.12f), // faint "unlit" segment
    )
}

/** Six columns of small keys, each with its 2nd function printed above it. */
@Composable
private fun FunctionKeys(state: CalculatorUiState, onKey: (CalcKey) -> Unit, onToggleSecond: () -> Unit) {
    val second = state.secondActive
    fun fn(primary: String, secondary: String?): () -> Unit = {
        onKey(CalcKey.Function(if (second && secondary != null) secondary else primary))
    }
    Column(verticalArrangement = Arrangement.spacedBy(FunctionSpacing)) {
        Row(horizontalArrangement = Arrangement.spacedBy(FunctionSpacing)) {
            SciKey("2nd", null, second, KeyKind.Blue, cd = stringResource(R.string.cd_second), onClick = onToggleSecond)
            SciKey(if (state.angleMode == AngleMode.DEG) "DEG" else "RAD", null, second, KeyKind.Blue,
                cd = stringResource(R.string.cd_angle)) { onKey(CalcKey.ToggleAngle) }
            SciKey("MC", null, second, cd = stringResource(R.string.cd_mc)) { onKey(CalcKey.MemoryClear) }
            SciKey("MR", null, second, cd = stringResource(R.string.cd_mr)) { onKey(CalcKey.MemoryRecall) }
            SciKey("M−", null, second, cd = stringResource(R.string.cd_mminus)) { onKey(CalcKey.MemorySubtract) }
            SciKey("M+", null, second, cd = stringResource(R.string.cd_mplus)) { onKey(CalcKey.MemoryAdd) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(FunctionSpacing)) {
            SciKey("√", "x²", second) { if (second) onKey(CalcKey.Square) else onKey(CalcKey.Function("√(")) }
            SciKey("xʸ", null, second) { onKey(CalcKey.Operator('^')) }
            SciKey("log", "10ˣ", second, onClick = fn("log(", "10^("))
            SciKey("ln", "eˣ", second, onClick = fn("ln(", "e^("))
            SciKey("π", null, second) { onKey(CalcKey.Constant('π')) }
            SciKey("e", null, second) { onKey(CalcKey.Constant('e')) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(FunctionSpacing)) {
            SciKey("(", null, second) { onKey(CalcKey.LeftParen) }
            SciKey(")", null, second) { onKey(CalcKey.RightParen) }
            SciKey("sin", "sin⁻¹", second, onClick = fn("sin(", "sin⁻¹("))
            SciKey("cos", "cos⁻¹", second, onClick = fn("cos(", "cos⁻¹("))
            SciKey("tan", "tan⁻¹", second, onClick = fn("tan(", "tan⁻¹("))
            SciKey("%", null, second) { onKey(CalcKey.Percent) }
        }
    }
}

/** Five columns of big keys, like the lower half of a real calculator. */
@Composable
private fun NumberKeys(onKey: (CalcKey) -> Unit) {
    // One exact column width for every row, so the double-width "=" lines up with the keys above.
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val unit = (maxWidth - NumberSpacing * 4) / 5
        val wide = unit * 2 + NumberSpacing
        Column(verticalArrangement = Arrangement.spacedBy(NumberSpacing)) {
            Row(horizontalArrangement = Arrangement.spacedBy(NumberSpacing)) {
                Digits("789", unit, onKey)
                NumKey("DEL", unit, KeyKind.Orange, 18, cd = stringResource(R.string.cd_backspace)) { onKey(CalcKey.Backspace) }
                NumKey("AC", unit, KeyKind.Orange, 18, cd = stringResource(R.string.cd_clear)) { onKey(CalcKey.Clear) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(NumberSpacing)) {
                Digits("456", unit, onKey)
                NumKey("×", unit) { onKey(CalcKey.Operator('×')) }
                NumKey("÷", unit) { onKey(CalcKey.Operator('÷')) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(NumberSpacing)) {
                Digits("123", unit, onKey)
                NumKey("+", unit) { onKey(CalcKey.Operator('+')) }
                NumKey("−", unit) { onKey(CalcKey.Operator('-')) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(NumberSpacing)) {
                NumKey("0", unit) { onKey(CalcKey.Digit('0')) }
                NumKey(".", unit) { onKey(CalcKey.Dot) }
                NumKey("EXP", unit, fontSize = 17) { onKey(CalcKey.Exp) }
                NumKey("=", wide) { onKey(CalcKey.Equals) }
            }
        }
    }
}

@Composable
private fun Digits(chars: String, width: Dp, onKey: (CalcKey) -> Unit) {
    chars.forEach { c -> NumKey(c.toString(), width) { onKey(CalcKey.Digit(c)) } }
}

@Composable
private fun NumKey(
    label: String,
    width: Dp,
    kind: KeyKind = KeyKind.Number,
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
        depth = NumberDepth,
        modifier = Modifier.width(width).height(NumberKeyHeight),
    )
}

/** A small key with its second function printed above it in orange. */
@Composable
private fun RowScope.SciKey(
    label: String,
    secondary: String?,
    secondActive: Boolean,
    kind: KeyKind = KeyKind.Function,
    cd: String? = null,
    onClick: () -> Unit,
) {
    val s = LocalSurfaces.current
    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        SecondLabel(secondary, secondActive, s.secondLabel)
        Key3D(
            kind = kind,
            onClick = onClick,
            label = label,
            contentDescription = cd,
            fontSize = if (label.length > 3) 13.sp else 16.sp,
            depth = SmallDepth,
            modifier = Modifier.fillMaxWidth().height(FunctionKeyHeight),
        )
    }
}

@Composable
private fun SecondLabel(text: String?, active: Boolean, color: Color) {
    Box(Modifier.height(SecondLabelHeight), contentAlignment = Alignment.Center) {
        if (text != null) {
            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                color = if (active) color else color.copy(alpha = 0.8f),
                maxLines = 1,
            )
        }
    }
}
