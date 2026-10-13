package ua.kpi.tv33.tes.ui.viewmodel

import ua.kpi.tv33.tes.domain.FormErrors

// Стан форми введення параметрів станції
data class FormState(
    val stationName: String = "ТЕЦ-1",
    val gasFlow: String = "120",
    val heatValue: String = "34",
    val efficiency: String = "52",
    val errors: FormErrors = FormErrors(),
    val isSaving: Boolean = false,
    val lastPower: Double? = null
)
