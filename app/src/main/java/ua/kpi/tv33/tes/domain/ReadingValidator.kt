package ua.kpi.tv33.tes.domain

data class ValidationResult(
    val gasFlowError: String? = null,
    val heatValueError: String? = null,
    val efficiencyError: String? = null
) {
    val isValid: Boolean get() = gasFlowError == null && heatValueError == null && efficiencyError == null
}

object ReadingValidator {

    fun validate(gasFlow: String, heatValue: String, efficiency: String): ValidationResult {
        return ValidationResult(
            gasFlowError = check(gasFlow, 1.0, 200_000.0, "Витрата газу"),
            heatValueError = check(heatValue, 30.0, 40.0, "Теплота згоряння"),
            efficiencyError = check(efficiency, 10.0, 65.0, "ККД")
        )
    }

    fun parse(s: String): Double? = s.trim().replace(',', '.').toDoubleOrNull()

    private fun check(raw: String, min: Double, max: Double, name: String): String? {
        if (raw.isBlank()) return "$name: поле не заповнене"
        val v = parse(raw) ?: return "$name: потрібне число"
        if (v < min || v > max) return "$name: допустимо від ${fmt(min)} до ${fmt(max)}"
        return null
    }

    private fun fmt(v: Double) = if (v % 1.0 == 0.0) v.toLong().toString() else v.toString()
}
