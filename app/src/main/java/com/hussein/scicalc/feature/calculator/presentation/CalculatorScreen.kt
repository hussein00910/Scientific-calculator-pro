package com.hussein.scicalc.feature.calculator.presentation

import androidx.compose.foundation.background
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
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hussein.scicalc.R
import com.hussein.scicalc.core.ui.components.Key3D
import com.hussein.scicalc.core.ui.icons.AppIcons
import com.hussein.scicalc.core.ui.theme.KeyKind
import com.hussein.scicalc.feature.calculator.domain.CalcKey
import com.hussein.scicalc.feature.calculator.domain.EvalError

private val KeySpacing = 10.dp
private val KeyHeight = 66.dp // comfortably above the 48dp minimum touch target

@Composable
fun CalculatorRoute(viewModel: CalculatorViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    CalculatorScreen(state = state, onKey = viewModel::onKey)
}

@Composable
fun CalculatorScreen(state: CalculatorUiState, onKey: (CalcKey) -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        // Title follows the Arabic right-to-left direction.
        Text(
            text = stringResource(R.string.title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        )

        // Maths is always written left-to-right, even inside an Arabic interface.
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Display(state, Modifier.weight(1f).fillMaxWidth())
            Spacer(Modifier.height(16.dp))
            Keypad(onKey)
        }
    }
}

@Composable
private fun Display(state: CalculatorUiState, modifier: Modifier) {
    val expr = state.expression.replace('-', '−')
    val size = when {
        expr.length <= 9 -> 56.sp
        expr.length <= 14 -> 44.sp
        expr.length <= 20 -> 34.sp
        else -> 26.sp
    }
    Column(
        modifier
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(24.dp))
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.End,
    ) {
        state.previousExpression?.let {
            Text(
                text = it.replace('-', '−') + " =",
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                maxLines = 1,
            )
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
            EvalError.SYNTAX, EvalError.OVERFLOW -> stringResource(R.string.error_generic)
            null -> state.preview?.let { "= ${it.replace('-', '−')}" }
        }
        Box(Modifier.height(36.dp), contentAlignment = Alignment.CenterEnd) {
            if (secondary != null) {
                // Error messages are Arabic, so let them lay out right-to-left.
                CompositionLocalProvider(
                    LocalLayoutDirection provides if (state.error != null) LayoutDirection.Rtl else LayoutDirection.Ltr,
                ) {
                    Text(
                        text = secondary,
                        fontSize = 24.sp,
                        color = if (state.error != null) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun Keypad(onKey: (CalcKey) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(KeySpacing)) {
        KeyRow {
            K("C", KeyKind.Clear, CalcKey.Clear, onKey, cd = stringResource(R.string.cd_clear))
            K("(", KeyKind.Function, CalcKey.LeftParen, onKey)
            K(")", KeyKind.Function, CalcKey.RightParen, onKey)
            Key3D(
                kind = KeyKind.Clear,
                onClick = { onKey(CalcKey.Backspace) },
                icon = AppIcons.Backspace,
                contentDescription = stringResource(R.string.cd_backspace),
                modifier = Modifier.weight(1f).height(KeyHeight),
            )
        }
        KeyRow {
            digits("789", onKey)
            K("÷", KeyKind.Operator, CalcKey.Operator('÷'), onKey)
        }
        KeyRow {
            digits("456", onKey)
            K("×", KeyKind.Operator, CalcKey.Operator('×'), onKey)
        }
        KeyRow {
            digits("123", onKey)
            K("−", KeyKind.Operator, CalcKey.Operator('-'), onKey)
        }
        KeyRow {
            K("%", KeyKind.Function, CalcKey.Percent, onKey)
            K("0", KeyKind.Number, CalcKey.Digit('0'), onKey)
            K(".", KeyKind.Number, CalcKey.Dot, onKey)
            K("+", KeyKind.Operator, CalcKey.Operator('+'), onKey)
        }
        KeyRow {
            K("=", KeyKind.Equals, CalcKey.Equals, onKey, size = 32)
        }
    }
}

@Composable
private fun KeyRow(content: @Composable RowScope.() -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(KeySpacing), content = content)
}

@Composable
private fun RowScope.digits(chars: String, onKey: (CalcKey) -> Unit) {
    chars.forEach { c -> K(c.toString(), KeyKind.Number, CalcKey.Digit(c), onKey) }
}

@Composable
private fun RowScope.K(
    label: String,
    kind: KeyKind,
    key: CalcKey,
    onKey: (CalcKey) -> Unit,
    cd: String? = null,
    size: Int = 26,
) {
    Key3D(
        kind = kind,
        onClick = { onKey(key) },
        label = label,
        contentDescription = cd,
        fontSize = size.sp,
        modifier = Modifier.weight(1f).height(KeyHeight),
    )
}
