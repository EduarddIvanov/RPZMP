package ua.kpi.tv33.tes

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import ua.kpi.tv33.tes.domain.AuthValidator

class AuthValidatorTest {

    private val validator = AuthValidator()

    @Test
    fun validEmailAccepted() {
        assertTrue(validator.isEmailValid("user@example.com"))
    }

    @Test
    fun invalidEmailRejected() {
        assertFalse(validator.isEmailValid("user"))
    }

    @Test
    fun shortPasswordRejected() {
        assertFalse(validator.isPasswordValid("123"))
    }

    @Test
    fun matchingPasswordsAccepted() {
        assertTrue(validator.doPasswordsMatch("secret1", "secret1"))
    }

    @Test
    fun differentPasswordsRejected() {
        assertFalse(validator.doPasswordsMatch("secret1", "secret2"))
    }
}
