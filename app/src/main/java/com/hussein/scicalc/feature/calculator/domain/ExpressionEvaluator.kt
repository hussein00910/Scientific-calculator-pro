package com.hussein.scicalc.feature.calculator.domain

import java.math.BigDecimal
import java.math.MathContext

/** Why an expression could not be evaluated. Mapped to Arabic text in the UI layer. */
enum class EvalError { SYNTAX, DIVISION_BY_ZERO, OVERFLOW }

sealed interface EvalResult {
    data class Success(val value: Double) : EvalResult
    data class Failure(val error: EvalError) : EvalResult
}

/**
 * Recursive-descent evaluator for the calculator's own expression syntax.
 *
 * Symbols: digits, '.', '+', '-', '×', '÷', '(', ')', '%'.
 * Grammar (lowest to highest precedence):
 *   expr    = term (('+' | '-') term)*
 *   term    = unary (('×' | '÷' | implicit) unary)*     // "2(3)" == 2×3
 *   unary   = '-' unary | postfix
 *   postfix = primary '%'*                              // x% == x/100
 *   primary = number | '(' expr ')'
 * Missing closing parentheses are added automatically.
 *
 * Pure Kotlin on purpose: it is fast enough (microseconds per expression), so a Rust/NDK
 * engine is not needed, and it can be unit-tested on the plain JVM.
 */
object ExpressionEvaluator {

    fun evaluate(input: String): EvalResult {
        if (input.isBlank()) return EvalResult.Failure(EvalError.SYNTAX)
        return try {
            val tokens = tokenize(input)
            val parser = Parser(tokens)
            val value = parser.parseExpression()
            if (!parser.atEnd()) throw ParseException()
            when {
                value.isNaN() -> EvalResult.Failure(EvalError.SYNTAX)
                value.isInfinite() -> EvalResult.Failure(EvalError.OVERFLOW)
                else -> EvalResult.Success(value)
            }
        } catch (_: DivisionByZeroException) {
            EvalResult.Failure(EvalError.DIVISION_BY_ZERO)
        } catch (_: ParseException) {
            EvalResult.Failure(EvalError.SYNTAX)
        }
    }

    /** Formats a result to at most 12 significant digits, switching to E-notation for extremes. */
    fun format(value: Double): String {
        if (value == 0.0) return "0" // also normalises -0.0
        val rounded = BigDecimal(value).round(MathContext(12)).stripTrailingZeros()
        val abs = rounded.abs()
        return if (abs >= BigDecimal("1e12") || abs < BigDecimal("1e-9")) {
            val parts = String.format(java.util.Locale.US, "%.10E", rounded).split("E")
            val mantissa = parts[0].trimEnd('0').trimEnd('.')
            val exponent = parts[1].toInt()
            "${mantissa}E$exponent"
        } else {
            rounded.toPlainString()
        }
    }

    // ---------------------------------------------------------------- tokenizer

    private sealed interface Token {
        data class Num(val value: Double) : Token
        data class Op(val symbol: Char) : Token
        data object LParen : Token
        data object RParen : Token
        data object Percent : Token
    }

    private class ParseException : RuntimeException()
    private class DivisionByZeroException : RuntimeException()

    private fun tokenize(input: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        var open = 0
        while (i < input.length) {
            val c = input[i]
            when {
                c.isWhitespace() -> i++
                c.isDigit() || c == '.' -> {
                    val start = i
                    while (i < input.length && (input[i].isDigit() || input[i] == '.')) i++
                    // Optional exponent, e.g. "1.5E15" or "1E-10": results are shown in this
                    // form, so the calculator must be able to keep calculating with them.
                    if (i < input.length && input[i] == 'E') {
                        i++
                        if (i < input.length && (input[i] == '-' || input[i] == '−' || input[i] == '+')) i++
                        val expStart = i
                        while (i < input.length && input[i].isDigit()) i++
                        if (i == expStart) throw ParseException()
                    }
                    val text = input.substring(start, i).replace('−', '-')
                    val mantissa = text.substringBefore('E')
                    if (mantissa.count { it == '.' } > 1 || mantissa == ".") throw ParseException()
                    tokens += Token.Num(text.toDouble())
                }
                c == '+' || c == '-' || c == '×' || c == '÷' -> { tokens += Token.Op(c); i++ }
                c == '−' -> { tokens += Token.Op('-'); i++ } // typographic minus
                c == '*' -> { tokens += Token.Op('×'); i++ }
                c == '/' -> { tokens += Token.Op('÷'); i++ }
                c == '(' -> { tokens += Token.LParen; open++; i++ }
                c == ')' -> { tokens += Token.RParen; open--; i++ }
                c == '%' -> { tokens += Token.Percent; i++ }
                else -> throw ParseException()
            }
        }
        repeat(maxOf(open, 0)) { tokens += Token.RParen } // auto-close
        return tokens
    }

    // ---------------------------------------------------------------- parser

    private class Parser(private val tokens: List<Token>) {
        private var pos = 0

        fun atEnd() = pos >= tokens.size
        private fun peek(): Token? = tokens.getOrNull(pos)

        fun parseExpression(): Double {
            var left = parseTerm()
            while (true) {
                val t = peek()
                if (t is Token.Op && (t.symbol == '+' || t.symbol == '-')) {
                    pos++
                    val right = parseTerm()
                    left = if (t.symbol == '+') left + right else left - right
                } else return left
            }
        }

        private fun parseTerm(): Double {
            var left = parseUnary()
            while (true) {
                val t = peek()
                when {
                    t is Token.Op && t.symbol == '×' -> { pos++; left *= parseUnary() }
                    t is Token.Op && t.symbol == '÷' -> {
                        pos++
                        val right = parseUnary()
                        if (right == 0.0) throw DivisionByZeroException()
                        left /= right
                    }
                    // implicit multiplication: "2(3)", "(2)(3)", "(2)3"
                    t is Token.LParen || t is Token.Num -> left *= parseUnary()
                    else -> return left
                }
            }
        }

        private fun parseUnary(): Double {
            val t = peek()
            if (t is Token.Op && t.symbol == '-') { pos++; return -parseUnary() }
            if (t is Token.Op && t.symbol == '+') { pos++; return parseUnary() }
            return parsePostfix()
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (peek() is Token.Percent) { pos++; value /= 100.0 }
            return value
        }

        private fun parsePrimary(): Double {
            return when (val t = peek()) {
                is Token.Num -> { pos++; t.value }
                is Token.LParen -> {
                    pos++
                    val v = parseExpression()
                    if (peek() !is Token.RParen) throw ParseException()
                    pos++
                    v
                }
                else -> throw ParseException()
            }
        }
    }
}
