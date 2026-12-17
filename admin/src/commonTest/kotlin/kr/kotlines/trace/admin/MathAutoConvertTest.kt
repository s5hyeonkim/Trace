package kr.kotlines.trace.admin

import kr.kotlines.trace.admin.math.MathAutoConvert
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MathAutoConvertTest {
    @Test fun operators() {
        assertEquals("x ≤ 3 → y ≥ 2", MathAutoConvert.convert("x <= 3 -> y >= 2"))
        assertEquals("2×f′(x)", MathAutoConvert.convert("2*f'(x)"))
    }

    @Test fun wordTokens() {
        assertEquals("√2 + π + ∞", MathAutoConvert.convert("sqrt2 + pi + inf"))
        assertEquals("∛8 = 2, ∜16", MathAutoConvert.convert("cbrt8 = 2, root4 16"))
    }

    @Test fun keepsWordsContainingTokens() {
        assertEquals("spin info", MathAutoConvert.convert("spin info"))
    }

    @Test fun cycles() {
        assertEquals("<", MathAutoConvert.nextInCycle("≤"))
        assertEquals("≤", MathAutoConvert.nextInCycle("<"))
        assertEquals("∛", MathAutoConvert.nextInCycle("√"))
        assertEquals("√", MathAutoConvert.nextInCycle("⁵√"))
        assertEquals("cos", MathAutoConvert.nextInCycle("sin"))
        assertNull(MathAutoConvert.nextInCycle("x"))
    }
}
