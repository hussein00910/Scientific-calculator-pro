package com.hussein.scicalc.feature.calculator.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CalculatorInputTest {

    private fun type(keys: String, start: InputState = InputState()): InputState =
        keys.fold(start) { st, c ->
            val key = when (c) {
                in '0'..'9' -> CalcKey.Digit(c)
                '+', '-', '×', '÷' -> CalcKey.Operator(c)
                '.' -> CalcKey.Dot
                '(' -> CalcKey.LeftParen
                ')' -> CalcKey.RightParen
                '%' -> CalcKey.Percent
                '<' -> CalcKey.Backspace
                'C' -> CalcKey.Clear
                '=' -> CalcKey.Equals
                else -> error("unknown key $c")
            }
            CalculatorInput.reduce(st, key)
        }

    @Test fun typingAndEquals() {
        val s = type("12+3=")
        assertEquals("15", s.expression)
        assertEquals("12+3", s.previousExpression)
    }

    @Test fun operatorReplacesOperator() {
        assertEquals("5×", type("5+×").expression)
        assertEquals("5×-", type("5×-").expression)
        assertEquals("5+", type("5×-+").expression)
    }

    @Test fun cannotStartWithBinaryOperator() {
        assertEquals("", type("×").expression)
        assertEquals("-", type("-").expression)
    }

    @Test fun singleDotPerNumber() {
        assertEquals("1.5", type("1..5").expression)
        assertEquals("0.5", type(".5").expression)
        assertEquals("1.5+0.2", type("1.5+.2").expression)
    }

    @Test fun leadingZeroReplaced() {
        assertEquals("7", type("07").expression)
        assertEquals("0.07", type("0.07").expression)
    }

    @Test fun parenthesesMustBalance() {
        assertEquals("", type(")").expression)
        assertEquals("(2)", type("(2))").expression)
        assertEquals("(", type("()").expression)
    }

    @Test fun continueAfterResult() {
        assertEquals("15+", type("12+3=+").expression)
        assertEquals("4", type("12+3=4").expression)  // a digit starts a new calculation
    }

    @Test fun continueFromENotationResult() {
        val big = type("1000000×1000000000=")
        assertEquals("1E15", big.expression)
        val s = type("+1000000000000000=", big)
        assertEquals("2E15", s.expression)
        assertNull(s.error)
        assertEquals("1E15", type("+<.", big).expression) // no decimal point inside an exponent
    }

    @Test fun errorIsReportedAndClearedOnNextKey() {
        val s = type("5÷0=")
        assertEquals(EvalError.DIVISION_BY_ZERO, s.error)
        assertEquals("5÷0", s.expression)
        assertNull(type("<", s).error)
    }

    @Test fun livePreview() {
        assertEquals("14", CalculatorInput.preview(type("2+3×4")))
        assertNull(CalculatorInput.preview(type("23")))
        assertNull(CalculatorInput.preview(type("2+")))
    }
}
