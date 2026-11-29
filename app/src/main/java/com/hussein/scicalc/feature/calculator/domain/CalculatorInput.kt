package com.hussein.scicalc.feature.calculator.domain

/** Every key on the keypad. */
sealed interface CalcKey {
    data class Digit(val char: Char) : CalcKey
    data class Operator(val symbol: Char) : CalcKey // '+', '-', '×', '÷', '^'
    /** A function that opens a parenthesis, e.g. "sin(", "√(", "10^(", "e^(". */
    data class Function(val token: String) : CalcKey
    data class Constant(val symbol: Char) : CalcKey // 'π' or 'e'
    data object Square : CalcKey
    /** EXP: "×10^(" for scientific notation, e.g. 5 EXP 3 = 5000. */
    data object Exp : CalcKey
    data object Dot : CalcKey
    data object LeftParen : CalcKey
    data object RightParen : CalcKey
    data object Percent : CalcKey
    data object Backspace : CalcKey
    data object Clear : CalcKey
    data object Equals : CalcKey
    data object ToggleAngle : CalcKey
    data object MemoryClear : CalcKey
    data object MemoryRecall : CalcKey
    data object MemoryAdd : CalcKey
    data object MemorySubtract : CalcKey
}

/** Immutable editing state of the calculator. */
data class InputState(
    val expression: String = "",
    /** The expression that produced the number now shown, e.g. "2+3" after pressing '='. */
    val previousExpression: String? = null,
    val error: EvalError? = null,
    val justEvaluated: Boolean = false,
    val angleMode: AngleMode = AngleMode.DEG,
    /** Calculator memory (M). Null when empty. */
    val memory: Double? = null,
)

/**
 * Pure state machine: (state, key) -> new state. It contains every typing rule
 * (no double operators, one decimal point per number, balanced parentheses...).
 */
object CalculatorInput {

    const val MAX_LENGTH = 120
    private const val OPERATORS = "+-×÷^"

    /**
     * Function names removed as one unit by backspace (longest first). "10^(" and "e^(" are
     * not listed: they can also be typed key by key, and each of their characters is valid alone.
     */
    private val MULTI_CHAR_TOKENS = listOf(
        "sin⁻¹(", "cos⁻¹(", "tan⁻¹(", "sin(", "cos(", "tan(", "log(", "ln(", "√(",
    )

    fun reduce(state: InputState, key: CalcKey): InputState {
        val s = state.copy(error = null)
        return when (key) {
            is CalcKey.Digit -> digit(s, key.char)
            is CalcKey.Operator -> operator(s, key.symbol)
            is CalcKey.Function -> function(s, key.token)
            is CalcKey.Constant -> constant(s, key.symbol)
            CalcKey.Square -> postfix(s, "²")
            CalcKey.Exp -> exp(s)
            CalcKey.Dot -> dot(s)
            CalcKey.LeftParen -> leftParen(s)
            CalcKey.RightParen -> rightParen(s)
            CalcKey.Percent -> postfix(s, "%")
            CalcKey.Backspace -> backspace(s)
            CalcKey.Clear -> InputState(angleMode = s.angleMode, memory = s.memory)
            CalcKey.Equals -> equals(s)
            CalcKey.ToggleAngle -> s.copy(
                angleMode = if (s.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG,
            )
            CalcKey.MemoryClear -> s.copy(memory = null)
            CalcKey.MemoryRecall -> memoryRecall(s)
            CalcKey.MemoryAdd -> memoryUpdate(s, sign = 1.0)
            CalcKey.MemorySubtract -> memoryUpdate(s, sign = -1.0)
        }
    }

    /** Result preview shown while typing; null when there is nothing useful to show. */
    fun preview(state: InputState): String? {
        if (state.justEvaluated || state.error != null) return null
        val expr = state.expression
        if (expr.isEmpty() || expr.all { it.isDigit() || it == '.' }) return null
        val result = ExpressionEvaluator.evaluate(expr, state.angleMode) as? EvalResult.Success ?: return null
        val text = ExpressionEvaluator.format(result.value)
        return if (text == expr) null else text
    }

    // ------------------------------------------------------------------ rules

    /** True if [c] can end an operand, so an operator or ')' may follow it. */
    private fun endsOperand(c: Char) = c.isDigit() || c in ".)%²πe"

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

    private fun fresh(s: InputState, expression: String) =
        InputState(expression = expression, angleMode = s.angleMode, memory = s.memory)

    private fun digit(s: InputState, c: Char): InputState {
        if (s.justEvaluated) return fresh(s, c.toString())
        val number = currentNumber(s.expression)
        val before = s.expression.dropLast(number.length)
        if (number == "0" && !isExponent(s.expression, number) && !before.endsWith(".")) {
            // replace a leading zero: "0" -> "7", not "07"
            return s.copy(expression = before + c, previousExpression = null)
        }
        return append(s, c.toString())
    }

    private fun dot(s: InputState): InputState {
        if (s.justEvaluated) return fresh(s, "0.")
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
                // allow a negative factor: "2×-3", "2÷-3", "2^-3"
                if (op == '-' && (last == '×' || last == '÷' || last == '^')) return append(base, "-")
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
            last == '.' || endsOperand(last) -> append(base, op.toString())
            else -> base
        }
    }

    /** Functions (sin(, √(, ...) start a new calculation after '=', else are appended. */
    private fun function(s: InputState, token: String): InputState {
        if (s.justEvaluated) return fresh(s, token)
        return append(s, token)
    }

    private fun constant(s: InputState, symbol: Char): InputState {
        if (s.justEvaluated) return fresh(s, symbol.toString())
        return append(s, symbol.toString())
    }

    /** '%' and '²' apply to the operand just before them (or to the shown result). */
    private fun postfix(s: InputState, symbol: String): InputState {
        val expr = s.expression
        if (expr.isEmpty() || !endsOperand(expr.last())) return s
        return append(s, symbol)
    }

    /** After a number EXP means "×10^(", on its own it starts "10^(". */
    private fun exp(s: InputState): InputState {
        val base = if (s.justEvaluated) s.copy(justEvaluated = false) else s
        val expr = base.expression
        return if (expr.isNotEmpty() && endsOperand(expr.last())) append(base, "×10^(") else append(base, "10^(")
    }

    private fun leftParen(s: InputState): InputState {
        if (s.justEvaluated) return fresh(s, "(")
        return append(s, "(")
    }

    private fun rightParen(s: InputState): InputState {
        val expr = s.expression
        val open = expr.count { it == '(' } - expr.count { it == ')' }
        if (open <= 0 || expr.isEmpty()) return s
        return if (endsOperand(expr.last())) append(s, ")") else s
    }

    private fun backspace(s: InputState): InputState {
        if (s.justEvaluated) return fresh(s, "")
        val expr = s.expression
        val token = MULTI_CHAR_TOKENS.firstOrNull { expr.endsWith(it) }
        val cut = token?.length ?: 1
        return s.copy(expression = expr.dropLast(cut), previousExpression = null)
    }

    private fun equals(s: InputState): InputState {
        if (s.expression.isEmpty() || s.justEvaluated) return s
        return when (val r = ExpressionEvaluator.evaluate(s.expression, s.angleMode)) {
            is EvalResult.Success -> s.copy(
                expression = ExpressionEvaluator.format(r.value),
                previousExpression = closeParens(s.expression),
                justEvaluated = true,
            )
            is EvalResult.Failure -> s.copy(error = r.error)
        }
    }

    /** Adds the closing parentheses the user left open: "sin(25×6" -> "sin(25×6)". */
    fun closeParens(expr: String): String {
        val open = expr.count { it == '(' } - expr.count { it == ')' }
        return if (open > 0) expr + ")".repeat(open) else expr
    }

    /** Puts a result picked from the history on screen, ready to continue calculating. */
    fun load(state: InputState, expression: String, result: String): InputState = state.copy(
        expression = result,
        previousExpression = expression,
        error = null,
        justEvaluated = true,
    )

    // ------------------------------------------------------------------ memory

    /** M+ / M−: evaluates what is on screen, shows the result and adds it to memory. */
    private fun memoryUpdate(s: InputState, sign: Double): InputState {
        if (s.expression.isEmpty()) return s
        return when (val r = ExpressionEvaluator.evaluate(s.expression, s.angleMode)) {
            is EvalResult.Success -> {
                val evaluated = if (s.justEvaluated) s else s.copy(
                    expression = ExpressionEvaluator.format(r.value),
                    previousExpression = closeParens(s.expression),
                    justEvaluated = true,
                )
                evaluated.copy(memory = (s.memory ?: 0.0) + sign * r.value)
            }
            is EvalResult.Failure -> s.copy(error = r.error)
        }
    }

    /** MR inserts the stored number; after an operand it is multiplied ("2" MR -> "2×5"). */
    private fun memoryRecall(s: InputState): InputState {
        val m = s.memory ?: return s
        var text = ExpressionEvaluator.format(m)
        if (m < 0) text = "($text)"
        if (s.justEvaluated || s.expression.isEmpty()) return fresh(s, text)
        val last = s.expression.last()
        return if (endsOperand(last)) append(s, "×$text") else append(s, text)
    }
}
