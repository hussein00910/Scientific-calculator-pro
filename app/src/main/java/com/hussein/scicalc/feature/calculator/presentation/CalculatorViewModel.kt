package com.hussein.scicalc.feature.calculator.presentation

import androidx.lifecycle.ViewModel
import com.hussein.scicalc.feature.calculator.domain.CalcKey
import com.hussein.scicalc.feature.calculator.domain.CalculatorInput
import com.hussein.scicalc.feature.calculator.domain.EvalError
import com.hussein.scicalc.feature.calculator.domain.InputState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** What the calculator screen draws. Immutable. */
data class CalculatorUiState(
    val expression: String = "",
    val previousExpression: String? = null,
    val preview: String? = null,
    val error: EvalError? = null,
    val showingResult: Boolean = false,
)

class CalculatorViewModel : ViewModel() {

    private var input = InputState()

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    fun onKey(key: CalcKey) {
        input = CalculatorInput.reduce(input, key)
        _uiState.update {
            CalculatorUiState(
                expression = input.expression,
                previousExpression = input.previousExpression,
                preview = CalculatorInput.preview(input),
                error = input.error,
                showingResult = input.justEvaluated,
            )
        }
    }
}
