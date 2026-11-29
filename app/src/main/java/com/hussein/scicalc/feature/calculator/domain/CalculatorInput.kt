package com.hussein.scicalc.feature.calculator.domain

/** Every key on the keypad. */
sealed interface CalcKey {
    data class Digit(val char: Char) : CalcKey
    data class Operator(val symbol: Char) : CalcKey // '+', '-', '×', '÷'
    data object Dot : CalcKey
    data object LeftParen : CalcKey
    data object RightParen : CalcKey
    data object Percent : CalcKey
    data object Backspace : CalcKey
    data object Clear : CalcKey
    data object Equals : CalcKey
}

/** Immutable editing state of the calculator. */
data class InputState(
    val expression: String = "",
    /** The expression that produced the number now shown, e.g. "2+3" after pressing '='. */
    val previousExpression: String? = null,
    val error: EvalError? = null,
    val justEvaluated: Boolean = false,
)

/**
 * Pure state machine: (state, key) -> new state. It contains every typing rule
 * (no double operators, one decimal point per number, balanced parentheses...).
 */
object CalculatorInput {

    const val MAX_LENGTH = 100
    private const val OPERATORS = "+-×÷"

    fun reduce(state: InputState, key: CalcKey): InputState {
        val s = state.copy(error = null)
        return when (key) {
            is CalcKey.Digit -> digit(s, key.char)
            is CalcKey.Operator -> operator(s, key.symbol)
            CalcKey.Dot -> dot(s)
            CalcKey.LeftParen -> leftParen(s)
            CalcKey.RightParen -> rightParen(s)
            CalcKey.Percent -> percent(s)
            CalcKey.Backspace -> backspace(s)
            CalcKey.Clear -> InputState()
            CalcKey.Equals -> equals(s)
        }
    }

    /** Result preview shown while typing; null when there is nothing useful to show. */
    fun preview(state: InputState): String? {
        if (state.justEvaluated || state.error != null) return null
        val expr = state.expression
        if (expr.none { it in OPERATORS || it == '%' || it == '(' }) return null
        val result = ExpressionEvaluator.evaluate(expr) as? EvalResult.Success ?: return null
        val text = ExpressionEvaluator.format(result.value)
        return if (text == expr) null else text
    }

    // ------------------------------------------------------------------ rules

    private fun append(s: InputState, text: String): InputState {
        val newExpr = s.expression + text
        if (newExpr.length > MAX_LENGTH) return s
        return s.copy(expression = newExpr, justEvaluated = false, previousExpression = null)
    }

    /** Trailing digits/dot of the expression (the number currently being typed). */
    private fun currentNumber(expr: String): String =
        expr.takeLastWhile { it.isDigit() || it == '.' }

    /** True when [number] is the exponent part of an E-notation result ("1E15", "2E-9"). */
    private fun isExponent(expr: String, number: String): Boolean {
        val before = expr.dropLast(number.length)
        return before.endsWith("E") || before.endsWith("E-") || before.endsWith("E+")
    }

    private fun digit(s: InputState, c: Char): InputState {
        if (s.justEvaluated) return InputState(expression = c.toString())
        val number = currentNumber(s.expression)
        if (number == "0") { // replace a leading zero: "0" -> "7", not "07"
            return s.copy(expression = s.expression.dropLast(1) + c, previousExpression = null)
        }
        return append(s, c.toString())
    }

    private fun dot(s: InputState): InputState {
        if (s.justEvaluated) return InputState(expression = "0.")
        val number = currentNumber(s.expression)
        if ('.' in number || isExponent(s.expression, number)) return s
        return if (number.isEmpty()) append(s, "0.") else append(s, ".")
    }

    private fun operator(s: InputState, op: Char): InputState {
        val base = if (s.justEvaluated) s.copy(justEvaluated = false) else s
        val expr = base.expression
        if (expr.isEmpty()) return if (op == '-') append(base, "-") else base
        val last = expr.last()
        return when {
            last == '(' -> if (op == '-') append(base, "-") else base
            last in OPERATORS -> {
                // allow a negative factor: "2×-3", "2÷-3"
                if (op == '-' && (last == '×' || last == '÷')) return append(base, "-")
                var trimmed = expr.dropLast(1)
                // "2×-" + '+' -> "2+"
                if (trimmed.isNotEmpty() && trimmed.last() in OPERATORS) trimmed = trimmed.dropLast(1)
                if (trimmed.isEmpty() || trimmed.last() == '(') {
                    // nothing to apply a binary operator to; only a leading minus is allowed
                    val keep = if (op == '-') "$trimmed-" else trimmed
                    return base.copy(expression = keep)
                }
                base.copy(expression = trimmed + op)
            }
            else -> append(base, op.toString())
        }
    }

    private fun leftParen(s: InputState): InputState {
        if (s.justEvaluated) return InputState(expression = "(")
        return append(s, "(")
    }

    private fun rightParen(s: InputState): InputState {
        val expr = s.expression
        val open = expr.count { it == '(' } - expr.count { it == ')' }
        if (open <= 0 || expr.isEmpty()) return s
        val last = expr.last()
        return if (last.isDigit() || last == '.' || last == ')' || last == '%') {
            append(s, ")")
        } else s
    }

    private fun percent(s: InputState): InputState {
        val expr = s.expression
        if (expr.isEmpty()) return s
        val last = expr.last()
        return if (last.isDigit() || last == '.' || last == ')') append(s, "%") else s
    }

    private fun backspace(s: InputState): InputState {
        if (s.justEvaluated) return InputState()
        return s.copy(expression = s.expression.dropLast(1), previousExpression = null)
    }

    private fun equals(s: InputState): InputState {
        if (s.expression.isEmpty() || s.justEvaluated) return s
        return when (val r = ExpressionEvaluator.evaluate(s.expression)) {
            is EvalResult.Success -> InputState(
                expression = ExpressionEvaluator.format(r.value),
                previousExpression = s.expression,
                justEvaluated = true,
            )
            is EvalResult.Failure -> s.copy(error = r.error)
        }
    }
}
