package ua.kpi.tv33.tes

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import ua.kpi.tv33.tes.domain.ReadingValidator

class ReadingValidatorTest {

    private val validator = ReadingValidator()

    @Test
    fun correctInput_passes() {
        val errors = validator.validate("ТЕЦ-1", "120", "34", "52")
        assertTrue(errors.isValid)
    }

    @Test
    fun emptyName_fails() {
        val errors = validator.validate("", "120", "34", "52")
        assertNotNull(errors.name)
        assertFalse(errors.isValid)
    }

    @Test
    fun efficiencyOutOfRange_fails() {
        val errors = validator.validate("ТЕЦ-1", "120", "34", "150")
        assertNotNull(errors.efficiency)
    }

    @Test
    fun nonNumericGasFlow_fails() {
        val errors = validator.validate("ТЕЦ-1", "abc", "34", "52")
        assertNotNull(errors.gasFlow)
    }
}
