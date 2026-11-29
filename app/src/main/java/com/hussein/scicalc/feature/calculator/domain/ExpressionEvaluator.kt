package com.hussein.scicalc.feature.calculator.domain

import java.math.BigDecimal
import java.math.MathContext
import kotlin.math.abs
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/** Why an expression could not be evaluated. Mapped to Arabic text in the UI layer. */
enum class EvalError { SYNTAX, DIVISION_BY_ZERO, DOMAIN, OVERFLOW }

/** Unit used by trigonometric functions. */
enum class AngleMode { DEG, RAD }

sealed interface EvalResult {
    data class Success(val value: Double) : EvalResult
    data class Failure(val error: EvalError) : EvalResult
}

/**
 * Recursive-descent evaluator for the calculator's own expression syntax.
 *
 * Symbols: digits, '.', E-notation ("1.5E-10"), '+', '-', '×', '÷', '^', '(', ')', '%', '²',
 * constants 'π' and 'e', and functions written as name + '(':
 * sin( cos( tan( sin⁻¹( cos⁻¹( tan⁻¹( ln( log( √(
 *
 * Grammar (lowest to highest precedence):
 *   expr    = term (('+' | '-') term)*
 *   term    = unary (('×' | '÷' | implicit) unary)*     // "2π", "2(3)", "3sin(30)"
 *   unary   = '-' unary | power                          // -2^2 == -4
 *   power   = postfix ('^' unary)?                       // right-associative
 *   postfix = primary ('%' | '²')*                       // x% == x/100, x² == x^2
 *   primary = number | constant | function '(' expr ')' | '(' expr ')'
 * Missing closing parentheses are added automatically.
 *
 * Pure Kotlin on purpose: it is fast enough (microseconds per expression), so a Rust/NDK
 * engine is not needed, and it can be unit-tested on the plain JVM.
 */
object ExpressionEvaluator {

    /** Results closer to zero than this are shown as 0 (e.g. sin(180°) = 1.2E-16). */
    private const val TRIG_EPSILON = 1e-12

    fun evaluate(input: String, angleMode: AngleMode = AngleMode.DEG): EvalResult {
        if (input.isBlank()) return EvalResult.Failure(EvalError.SYNTAX)
        return try {
            val parser = Parser(tokenize(input), angleMode)
            val value = parser.parseExpression()
            if (!parser.atEnd()) throw CalcException(EvalError.SYNTAX)
            when {
                value.isNaN() -> EvalResult.Failure(EvalError.DOMAIN)
                value.isInfinite() -> EvalResult.Failure(EvalError.OVERFLOW)
                else -> EvalResult.Success(value)
            }
        } catch (e: CalcException) {
            EvalResult.Failure(e.error)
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
        data class Func(val name: String) : Token // already includes its '('
        data object LParen : Token
        data object RParen : Token
        data object Percent : Token
        data object Square : Token
    }

    private class CalcException(val error: EvalError) : RuntimeException()

    private fun syntax(): Nothing = throw CalcException(EvalError.SYNTAX)

    private val FUNCTIONS = setOf("sin", "cos", "tan", "sin⁻¹", "cos⁻¹", "tan⁻¹", "ln", "log", "√")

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
                        if (i == expStart) syntax()
                    }
                    val text = input.substring(start, i).replace('−', '-')
                    val mantissa = text.substringBefore('E')
                    if (mantissa.count { it == '.' } > 1 || mantissa == ".") syntax()
                    tokens += Token.Num(text.toDouble())
                }
                c == 'π' -> { tokens += Token.Num(Math.PI); i++ }
                c == '√' -> {
                    i++
                    if (i >= input.length || input[i] != '(') syntax()
                    i++; open++
                    tokens += Token.Func("√")
                }
                // No function name starts with 'e', so 'e' is always the constant: "esin(" is e·sin(.
                c == 'e' -> { tokens += Token.Num(Math.E); i++ }
                c in 'a'..'z' -> {
                    // Longest known name at this position ("sin⁻¹" before "sin").
                    val name = FUNCTIONS.filter { input.startsWith(it, i) }.maxByOrNull { it.length } ?: syntax()
                    i += name.length
                    if (i >= input.length || input[i] != '(') syntax()
                    i++; open++
                    tokens += Token.Func(name)
                }
                c == '+' || c == '-' || c == '×' || c == '÷' || c == '^' -> { tokens += Token.Op(c); i++ }
                c == '−' -> { tokens += Token.Op('-'); i++ } // typographic minus
                c == '*' -> { tokens += Token.Op('×'); i++ }
                c == '/' -> { tokens += Token.Op('÷'); i++ }
                c == '(' -> { tokens += Token.LParen; open++; i++ }
                c == ')' -> { tokens += Token.RParen; open--; i++ }
                c == '%' -> { tokens += Token.Percent; i++ }
                c == '²' -> { tokens += Token.Square; i++ }
                else -> syntax()
            }
        }
        repeat(maxOf(open, 0)) { tokens += Token.RParen } // auto-close
        return tokens
    }

    // ---------------------------------------------------------------- parser

    private class Parser(private val tokens: List<Token>, private val mode: AngleMode) {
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
                        if (right == 0.0) throw CalcException(EvalError.DIVISION_BY_ZERO)
                        left /= right
                    }
                    // implicit multiplication: "2(3)", "2π", "3sin(30)", "(2)3"
                    t is Token.LParen || t is Token.Num || t is Token.Func -> left *= parseUnary()
                    else -> return left
                }
            }
        }

        private fun parseUnary(): Double {
            val t = peek()
            if (t is Token.Op && t.symbol == '-') { pos++; return -parseUnary() }
            if (t is Token.Op && t.symbol == '+') { pos++; return parseUnary() }
            return parsePower()
        }

        private fun parsePower(): Double {
            val base = parsePostfix()
            val t = peek()
            if (t is Token.Op && t.symbol == '^') {
                pos++
                val exponent = parseUnary() // right-associative: 2^3^2 == 2^9
                if (base == 0.0 && exponent < 0) throw CalcException(EvalError.DIVISION_BY_ZERO)
                val r = base.pow(exponent)
                if (r.isNaN()) throw CalcException(EvalError.DOMAIN) // e.g. (-8)^0.5
                return r
            }
            return base
        }

        private fun parsePostfix(): Double {
            var value = parsePrimary()
            while (true) {
                when (peek()) {
                    Token.Percent -> { pos++; value /= 100.0 }
                    Token.Square -> { pos++; value *= value }
                    else -> return value
                }
            }
        }

        private fun parsePrimary(): Double = when (val t = peek()) {
            is Token.Num -> { pos++; t.value }
            is Token.LParen -> { pos++; parseExpression().also { expectRParen() } }
            is Token.Func -> {
                pos++
                val arg = parseExpression()
                expectRParen()
                apply(t.name, arg)
            }
            else -> syntax()
        }

        private fun expectRParen() {
            if (peek() !is Token.RParen) syntax()
            pos++
        }

        private fun toRad(x: Double) = if (mode == AngleMode.DEG) Math.toRadians(x) else x
        private fun fromRad(x: Double) = if (mode == AngleMode.DEG) Math.toDegrees(x) else x
        private fun snap(x: Double) = if (abs(x) < TRIG_EPSILON) 0.0 else x
        private fun domain(): Nothing = throw CalcException(EvalError.DOMAIN)

        private fun apply(name: String, x: Double): Double = when (name) {
            "sin" -> snap(sin(toRad(x)))
            "cos" -> snap(cos(toRad(x)))
            "tan" -> {
                val r = toRad(x)
                if (abs(cos(r)) < TRIG_EPSILON) domain() // tan(90°) is undefined
                snap(tan(r))
            }
            "sin⁻¹" -> if (x < -1 || x > 1) domain() else fromRad(asin(x))
            "cos⁻¹" -> if (x < -1 || x > 1) domain() else fromRad(acos(x))
            "tan⁻¹" -> fromRad(atan(x))
            "ln" -> if (x <= 0) domain() else ln(x)
            "log" -> if (x <= 0) domain() else log10(x)
            "√" -> if (x < 0) domain() else sqrt(x)
            else -> syntax()
        }
    }
}
