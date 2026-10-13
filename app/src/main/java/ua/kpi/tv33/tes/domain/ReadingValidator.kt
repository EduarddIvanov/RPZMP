package ua.kpi.tv33.tes.domain

// Результат перевірки форми: помилки за кожним полем
data class FormErrors(
    val name: String? = null,
    val gasFlow: String? = null,
    val heatValue: String? = null,
    val efficiency: String? = null
) {
    val isValid: Boolean
        get() = name == null && gasFlow == null && heatValue == null && efficiency == null
}

// Перевірка полів форми введення параметрів станції
class ReadingValidator(private val calculator: PowerCalculator = PowerCalculator()) {

    fun validate(name: String, gasFlow: String, heatValue: String, efficiency: String): FormErrors =
        FormErrors(
            name = if (name.isBlank()) "Вкажіть назву станції" else null,
            gasFlow = checkRange(gasFlow, 0.0, 5000.0, "Витрата газу: 0-5000 тис. м³/год"),
            heatValue = checkRange(heatValue, 1.0, 60.0, "Теплотворність: 1-60 МДж/м³"),
            efficiency = checkRange(efficiency, 1.0, 100.0, "ККД: 1-100 %")
        )

    private fun checkRange(raw: String, min: Double, max: Double, message: String): String? {
        val value = calculator.parse(raw) ?: return "Введіть число"
        return if (value < min || value > max) message else null
    }
}
