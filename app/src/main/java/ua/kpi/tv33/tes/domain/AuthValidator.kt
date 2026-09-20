package ua.kpi.tv33.tes.domain

// Перевірка полів входу та реєстрації
class AuthValidator {

    fun isEmailValid(email: String): Boolean =
        email.contains("@") && email.contains(".") && email.length >= 5

    fun isPasswordValid(password: String): Boolean = password.length >= 6

    fun doPasswordsMatch(password: String, confirm: String): Boolean =
        password == confirm && password.isNotEmpty()
}
