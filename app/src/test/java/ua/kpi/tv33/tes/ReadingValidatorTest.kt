package ua.kpi.tv33.tes

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import ua.kpi.tv33.tes.domain.ReadingValidator

class ReadingValidatorTest {

    @Test
    fun `valid values pass`() {
        assertTrue(ReadingValidator.validate("36000", "34", "38").isValid)
    }

    @Test
    fun `comma is accepted as decimal separator`() {
        assertEquals(34.5, ReadingValidator.parse("34,5")!!, 1e-9)
        assertTrue(ReadingValidator.validate("1000", "34,5", "40").isValid)
    }

    @Test
    fun `empty and non numeric fields give errors`() {
        val r = ReadingValidator.validate("", "abc", "38")
        assertFalse(r.isValid)
        assertNotNull(r.gasFlowError)
        assertNotNull(r.heatValueError)
        assertNull(r.efficiencyError)
    }

    @Test
    fun `values out of range are rejected`() {
        val r = ReadingValidator.validate("500000", "34", "90")
        assertNotNull(r.gasFlowError)
        assertNull(r.heatValueError)
        assertNotNull(r.efficiencyError)
    }
}
