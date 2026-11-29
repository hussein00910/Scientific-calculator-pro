package com.hussein.scicalc.feature.calculator.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class ScientificEvaluatorTest {

    private fun eval(s: String, mode: AngleMode = AngleMode.DEG): String =
        when (val r = ExpressionEvaluator.evaluate(s, mode)) {
            is EvalResult.Success -> ExpressionEvaluator.format(r.value)
            is EvalResult.Failure -> r.error.name
        }

    @Test fun trigInDegrees() {
        assertEquals("0.5", eval("sin(30)"))
        assertEquals("0.5", eval("cos(60)"))
        assertEquals("1", eval("tan(45)"))
        assertEquals("0", eval("sin(180)"))   // no 1.2E-16 noise
        assertEquals("0", eval("cos(90)"))
        assertEquals("DOMAIN", eval("tan(90)"))
    }

    @Test fun trigInRadians() {
        assertEquals("0", eval("sin(π)", AngleMode.RAD))
        assertEquals("-1", eval("cos(π)", AngleMode.RAD))
        assertEquals("1", eval("sin(π÷2)", AngleMode.RAD))
        assertEquals("DOMAIN", eval("tan(π÷2)", AngleMode.RAD))
    }

    @Test fun inverseTrig() {
        assertEquals("30", eval("sin⁻¹(0.5)"))
        assertEquals("60", eval("cos⁻¹(0.5)"))
        assertEquals("45", eval("tan⁻¹(1)"))
        assertEquals("1.57079632679", eval("sin⁻¹(1)", AngleMode.RAD))
        assertEquals("DOMAIN", eval("sin⁻¹(2)"))
    }

    @Test fun logarithms() {
        assertEquals("2", eval("log(100)"))
        assertEquals("1", eval("ln(e)"))
        assertEquals("DOMAIN", eval("ln(0)"))
        assertEquals("DOMAIN", eval("log(-1)"))
        assertEquals("1000", eval("10^(3)"))
        assertEquals("7.38905609893", eval("e^(2)"))
    }

    @Test fun rootsAndPowers() {
        assertEquals("3", eval("√(9)"))
        assertEquals("DOMAIN", eval("√(-4)"))
        assertEquals("8", eval("2^3"))
        assertEquals("512", eval("2^3^2"))     // right-associative
        assertEquals("-4", eval("-2^2"))
        assertEquals("0.125", eval("2^-3"))
        assertEquals("25", eval("5²"))
        assertEquals("16", eval("(1+3)²"))
        assertEquals("DIVISION_BY_ZERO", eval("0^-1"))
        assertEquals("DOMAIN", eval("(-8)^0.5"))
    }

    @Test fun constantsAndImplicitMultiplication() {
        assertEquals("3.14159265359", eval("π"))
        assertEquals("2.71828182846", eval("e"))
        assertEquals("6.28318530718", eval("2π"))
        assertEquals("1", eval("2sin(30)"))
        assertEquals("6", eval("√(4)3"))
    }

    @Test fun constantEBeforeFunctionsAndItself() {
        assertEquals("7.38905609893", eval("ee"))
        assertEquals("1.35914091423", eval("esin(30)"))
        assertEquals("20.0855369232", eval("ee^(2)"))
        assertEquals("2.71828182846", eval("eln(e)"))
    }

    @Test fun unknownNamesAreSyntaxErrors() {
        assertEquals("SYNTAX", eval("foo(2)"))
        assertEquals("SYNTAX", eval("sin2"))
    }
}
