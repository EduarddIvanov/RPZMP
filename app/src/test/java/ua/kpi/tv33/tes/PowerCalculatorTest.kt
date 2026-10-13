package ua.kpi.tv33.tes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import ua.kpi.tv33.tes.domain.PowerCalculator

class PowerCalculatorTest {

    private val calculator = PowerCalculator()

    @Test
    fun power_isComputedFromParameters() {
        // 120 тис. м³/год * 34 МДж/м³ * 52% ≈ 589.3 МВт
        val power = calculator.electricPower(120.0, 34.0, 52.0)
        assertEquals(589.3, power, 0.5)
    }

    @Test
    fun parse_acceptsComma() {
        assertEquals(12.5, calculator.parse("12,5"))
    }

    @Test
    fun parse_returnsNullForText() {
        assertNull(calculator.parse("abc"))
    }
}
