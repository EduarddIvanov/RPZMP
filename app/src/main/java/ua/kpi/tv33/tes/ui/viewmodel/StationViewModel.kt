package ua.kpi.tv33.tes.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.kpi.tv33.tes.data.StationReading
import ua.kpi.tv33.tes.data.StationRepository
import ua.kpi.tv33.tes.domain.PowerCalculator
import ua.kpi.tv33.tes.domain.ReadingValidator

// Керує станом форми та списком записів, зв'язує UI з репозиторієм
class StationViewModel(
    private val repository: StationRepository,
    private val calculator: PowerCalculator = PowerCalculator(),
    private val validator: ReadingValidator = ReadingValidator()
) : ViewModel() {

    private val _form = MutableStateFlow(FormState())
    val form: StateFlow<FormState> = _form.asStateFlow()

    // Список записів з Room як StateFlow для спостереження в UI
    val readings: StateFlow<List<StationReading>> =
        repository.readings.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun onNameChange(value: String) = _form.update { it.copy(stationName = value) }
    fun onGasFlowChange(value: String) = _form.update { it.copy(gasFlow = value) }
    fun onHeatValueChange(value: String) = _form.update { it.copy(heatValue = value) }
    fun onEfficiencyChange(value: String) = _form.update { it.copy(efficiency = value) }

    // Перевіряє форму та зберігає запис у базу
    fun save(onDone: () -> Unit) {
        val state = _form.value
        val errors = validator.validate(state.stationName, state.gasFlow, state.heatValue, state.efficiency)
        if (!errors.isValid) {
            _form.update { it.copy(errors = errors) }
            return
        }

        viewModelScope.launch {
            _form.update { it.copy(isSaving = true, errors = errors) }
            delay(400) // імітація фонової операції із індикатором завантаження

            val power = calculator.electricPower(
                calculator.parse(state.gasFlow)!!,
                calculator.parse(state.heatValue)!!,
                calculator.parse(state.efficiency)!!
            )
            repository.add(
                StationReading(
                    stationName = state.stationName.trim(),
                    gasFlow = calculator.parse(state.gasFlow)!!,
                    heatValue = calculator.parse(state.heatValue)!!,
                    efficiency = calculator.parse(state.efficiency)!!,
                    power = power
                )
            )
            _form.update { it.copy(isSaving = false, lastPower = power) }
            onDone()
        }
    }

    fun delete(reading: StationReading) = viewModelScope.launch { repository.remove(reading) }

    fun clearHistory() = viewModelScope.launch { repository.clearAll() }

    // Фабрика для передачі репозиторію у ViewModel
    class Factory(private val repository: StationRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            StationViewModel(repository) as T
    }
}
