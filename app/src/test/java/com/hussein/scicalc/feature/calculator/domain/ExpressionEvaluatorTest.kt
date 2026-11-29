package com.hussein.scicalc.feature.calculator.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ExpressionEvaluatorTest {

    private fun eval(s: String): String = when (val r = ExpressionEvaluator.evaluate(s)) {
        is EvalResult.Success -> ExpressionEvaluator.format(r.value)
        is EvalResult.Failure -> r.error.name
    }

    @Test fun basicArithmetic() {
        assertEquals("5", eval("2+3"))
        assertEquals("-1", eval("2-3"))
        assertEquals("6", eval("2×3"))
        assertEquals("2.5", eval("5÷2"))
    }

    @Test fun precedence() {
        assertEquals("14", eval("2+3×4"))
        assertEquals("20", eval("(2+3)×4"))
        assertEquals("1", eval("8÷4÷2"))
        assertEquals("3", eval("10-4-3"))
    }

    @Test fun unaryMinus() {
        assertEquals("-5", eval("-5"))
        assertEquals("-6", eval("2×-3"))
        assertEquals("5", eval("--5"))
    }

    @Test fun parenthesesAndImplicitMultiplication() {
        assertEquals("6", eval("2(3)"))
        assertEquals("12", eval("(2)(6)"))
        assertEquals("15", eval("(2+3)3"))
        assertEquals("20", eval("(2+3)×(4"))   // auto-closed
    }

    @Test fun percent() {
        assertEquals("0.5", eval("50%"))
        assertEquals("25", eval("50%×50"))
    }

    @Test fun floatingPointIsCleanedUp() {
        assertEquals("0.3", eval("0.1+0.2"))
        assertEquals("0.333333333333", eval("1÷3"))
    }

    @Test fun largeAndSmallNumbersUseENotation() {
        assertEquals("1E15", eval("1000000×1000000000"))
        assertEquals("1E-10", eval("1÷10000000000"))
    }

    @Test fun eNotationResultsCanBeReused() {
        assertEquals("2E15", eval("1E15+1E15"))
        assertEquals("1.5E-11", eval("1.5E-12×10"))
        assertEquals("SYNTAX", eval("1E"))
        assertEquals("SYNTAX", eval("1E-"))
    }

    @Test fun errors() {
        assertEquals("DIVISION_BY_ZERO", eval("5÷0"))
        assertEquals("SYNTAX", eval("2+"))
        assertEquals("SYNTAX", eval("1.2.3"))
        assertEquals("SYNTAX", eval(""))
        assertEquals("SYNTAX", eval("()"))
    }
}
