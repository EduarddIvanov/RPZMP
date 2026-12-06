package ua.kpi.tv33.tes

import org.junit.Assert.assertEquals
import org.junit.Test
import ua.kpi.tv33.tes.domain.PowerCalculator

class PowerCalculatorTest {

    @Test
    fun `fuel power from gas flow and heat value`() {
        // 36000 м³/год * 34 МДж/м³ / 3600 = 340 МВт
        assertEquals(340.0, PowerCalculator.fuelPowerMw(36_000.0, 34.0), 1e-9)
    }

    @Test
    fun `electric power takes efficiency into account`() {
        assertEquals(129.2, PowerCalculator.electricPowerMw(36_000.0, 34.0, 38.0), 1e-9)
    }

    @Test
    fun `co2 emissions per hour`() {
        // 10000 * 0.72 * 2.75 / 1000 = 19.8 т/год
        assertEquals(19.8, PowerCalculator.co2TonsPerHour(10_000.0), 1e-9)
    }

    @Test
    fun `specific consumption is zero when power is zero`() {
        assertEquals(0.0, PowerCalculator.specificGasConsumption(1000.0, 0.0), 0.0)
        assertEquals(250.0, PowerCalculator.specificGasConsumption(25_000.0, 100.0), 1e-9)
    }
}
