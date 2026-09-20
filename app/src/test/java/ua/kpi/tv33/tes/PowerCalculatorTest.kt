package ua.kpi.tv33.tes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import ua.kpi.tv33.tes.domain.PowerCalculator

class PowerCalculatorTest {

    private val calculator = PowerCalculator()

    @Test
    fun powerIsPositiveForValidInput() {
        val power = calculator.electricPower(gasFlow = 120.0, heatValue = 34.0, efficiency = 52.0)
        assertTrue(power > 0)
    }

    @Test
    fun zeroEfficiencyGivesZeroPower() {
        val power = calculator.electricPower(gasFlow = 120.0, heatValue = 34.0, efficiency = 0.0)
        assertEquals(0.0, power, 0.0001)
    }

    @Test
    fun parseAcceptsCommaAsDecimalSeparator() {
        assertEquals(3.5, calculator.parse("3,5")!!, 0.0001)
    }

    @Test
    fun parseReturnsNullForInvalidText() {
        assertNull(calculator.parse("abc"))
    }
}
