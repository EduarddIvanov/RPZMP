package ua.kpi.tv33.tes.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.kpi.tv33.tes.data.TesRepository
import ua.kpi.tv33.tes.data.local.ReadingEntity
import ua.kpi.tv33.tes.domain.PowerCalculator
import ua.kpi.tv33.tes.domain.ReadingValidator
import ua.kpi.tv33.tes.domain.ValidationResult

data class ReadingForm(
    val unitName: String = "ГТУ-1",
    val gasFlow: String = "",
    val heatValue: String = "34.0",
    val efficiency: String = "38",
    val note: String = "",
    val validation: ValidationResult = ValidationResult(),
    val saved: Boolean = false
) {
    // попередній розрахунок, поки користувач заповнює форму
    val previewPower: Double?
        get() {
            val f = ReadingValidator.parse(gasFlow) ?: return null
            val h = ReadingValidator.parse(heatValue) ?: return null
            val e = ReadingValidator.parse(efficiency) ?: return null
            return PowerCalculator.electricPowerMw(f, h, e)
        }
}

class JournalViewModel(
    private val repository: TesRepository,
    private val now: () -> Long = System::currentTimeMillis
) : ViewModel() {

    private val _form = MutableStateFlow(ReadingForm())
    val form: StateFlow<ReadingForm> = _form.asStateFlow()

    val readings: StateFlow<List<ReadingEntity>> =
        repository.readings().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun update(block: (ReadingForm) -> ReadingForm) = _form.update { block(it).copy(saved = false) }

    fun save() {
        val f = _form.value
        val v = ReadingValidator.validate(f.gasFlow, f.heatValue, f.efficiency)
        if (!v.isValid) {
            _form.update { it.copy(validation = v) }
            return
        }
        val gas = ReadingValidator.parse(f.gasFlow)!!
        val heat = ReadingValidator.parse(f.heatValue)!!
        val eff = ReadingValidator.parse(f.efficiency)!!
        val entity = ReadingEntity(
            timestamp = now(),
            unitName = f.unitName,
            gasFlow = gas,
            heatValue = heat,
            efficiency = eff,
            powerMw = PowerCalculator.electricPowerMw(gas, heat, eff),
            co2Tons = PowerCalculator.co2TonsPerHour(gas),
            note = f.note.trim()
        )
        viewModelScope.launch {
            repository.addReading(entity)
            _form.update { ReadingForm(unitName = it.unitName, heatValue = it.heatValue, efficiency = it.efficiency, saved = true) }
        }
    }

    fun delete(r: ReadingEntity) {
        viewModelScope.launch { repository.deleteReading(r) }
    }
}
