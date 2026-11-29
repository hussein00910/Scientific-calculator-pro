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
                '^' -> CalcKey.Operator('^')
                '²' -> CalcKey.Square
                'π' -> CalcKey.Constant('π')
                'e' -> CalcKey.Constant('e')
                's' -> CalcKey.Function("sin(")
                'r' -> CalcKey.Function("√(")
                'A' -> CalcKey.ToggleAngle
                'P' -> CalcKey.MemoryAdd
                'M' -> CalcKey.MemorySubtract
                'R' -> CalcKey.MemoryRecall
                'Z' -> CalcKey.MemoryClear
                'X' -> CalcKey.Exp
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

    @Test fun functionsAndBackspaceRemovesWholeToken() {
        assertEquals("sin(30", type("s30").expression)
        assertEquals("0.5", type("s30=").expression)
        assertEquals("2×", type("2×s<").expression)   // "sin(" removed in one press
        assertEquals("√(", type("2=r").expression)   // function after '=' starts fresh
    }

    @Test fun handTypedPowerIsDeletedOneCharAtATime() {
        assertEquals("10^", type("10^(<").expression)
        assertEquals("e^", type("e^(<").expression)
    }

    @Test fun angleModeAffectsResultAndSurvivesClear() {
        val rad = type("A")
        assertEquals(AngleMode.RAD, rad.angleMode)
        assertEquals("0", type("sπ)=", rad).expression)
        assertEquals(AngleMode.RAD, type("5C", rad).angleMode)
    }

    @Test fun powerSquareAndConstants() {
        assertEquals("8", type("2^3=").expression)
        assertEquals("2^-", type("2^-").expression)
        assertEquals("9", type("3²=").expression)
        assertEquals("", type("²").expression)          // needs an operand
        assertEquals("6.28318530718", type("2π=").expression)
    }

    @Test fun memory() {
        var s = type("5P")                 // M+ 5
        assertEquals(5.0, s.memory!!, 0.0)
        s = type("3P", s)                 // a digit after a result starts fresh, then M+ 3
        assertEquals(8.0, s.memory!!, 0.0)
        s = type("2M", s)
        assertEquals(6.0, s.memory!!, 0.0)
        assertEquals("2×6", type("C2R", s).expression)
        assertEquals("6", type("CR", s).expression)
        assertNull(type("Z", s).memory)
        assertEquals(6.0, type("C", s).memory!!, 0.0)  // C keeps memory
    }

    @Test fun previousExpressionShowsClosedParentheses() {
        assertEquals("sin(25×6)", type("s25×6=").previousExpression)
        assertEquals("((1+2))", CalculatorInput.closeParens("((1+2"))
    }

    @Test fun loadFromHistoryThenContinue() {
        val s = CalculatorInput.load(InputState(), "2+3", "5")
        assertEquals("5", s.expression)
        assertEquals("2+3", s.previousExpression)
        assertEquals("5×", type("×", s).expression)   // an operator continues from it
        assertEquals("7", type("7", s).expression)    // a digit starts a new calculation
    }

    @Test fun expKeyForScientificNotation() {
        assertEquals("5000", type("5X3=").expression)
        assertEquals("1000", type("X3=").expression)
        assertEquals("0.025", type("2.5X-2=").expression)
        assertEquals("15×10^(", type("12+3=X").expression)   // continues from a result
    }
}
