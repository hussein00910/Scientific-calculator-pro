package com.hussein.scicalc.feature.calculator.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hussein.scicalc.feature.calculator.domain.AngleMode
import com.hussein.scicalc.feature.calculator.domain.CalcKey
import com.hussein.scicalc.feature.calculator.domain.CalculatorInput
import com.hussein.scicalc.feature.calculator.domain.EvalError
import com.hussein.scicalc.feature.calculator.domain.InputState
import com.hussein.scicalc.feature.history.data.HistoryEntity
import com.hussein.scicalc.feature.history.data.HistoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** What the calculator screen draws. Immutable. */
data class CalculatorUiState(
    val expression: String = "",
    val previousExpression: String? = null,
    val preview: String? = null,
    val error: EvalError? = null,
    val showingResult: Boolean = false,
    val angleMode: AngleMode = AngleMode.DEG,
    val hasMemory: Boolean = false,
    /** "2nd" pressed: sin/cos/tan show their inverses, ln -> eˣ, log -> 10ˣ, √ -> x². */
    val secondActive: Boolean = false,
)

class CalculatorViewModel(private val history: HistoryRepository) : ViewModel() {

    private var input = InputState()
    private var second = false

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    fun onKey(key: CalcKey) {
        val before = input
        input = CalculatorInput.reduce(input, key)
        // A secondary function is used once, then the keys flip back.
        if (key is CalcKey.Function || key is CalcKey.Square) second = false
        // Every successful '=' is saved to the history, except a bare number ("5 = 5").
        if (key == CalcKey.Equals && input.justEvaluated && !before.justEvaluated) {
            val expression = input.previousExpression ?: return publish()
            val result = input.expression
            val trivial = expression == result || expression.all { it.isDigit() || it == '.' }
            if (!trivial) {
                val mode = input.angleMode.name
                viewModelScope.launch { history.add(expression, result, mode) }
            }
        }
        publish()
    }

    fun onToggleSecond() {
        second = !second
        publish()
    }

    /** A result tapped in the history screen comes back to the calculator. */
    fun loadFromHistory(entry: HistoryEntity) {
        input = CalculatorInput.load(input, entry.expression, entry.result)
        publish()
    }

    private fun publish() {
        _uiState.value = CalculatorUiState(
            expression = input.expression,
            previousExpression = input.previousExpression,
            preview = CalculatorInput.preview(input),
            error = input.error,
            showingResult = input.justEvaluated,
            angleMode = input.angleMode,
            hasMemory = input.memory != null,
            secondActive = second,
        )
    }
}
