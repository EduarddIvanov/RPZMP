package ua.kpi.tv33.solar.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.kpi.tv33.solar.data.SolarRepository
import ua.kpi.tv33.solar.data.model.SolarForecast
import ua.kpi.tv33.solar.data.model.SolarStation
import ua.kpi.tv33.solar.data.remote.NetworkResult

// Стан UI. ViewModel тримає його у StateFlow, а Compose-екрани спостерігають.
data class UiState(
    val loading: Boolean = false,
    val authorized: Boolean = false,
    val stations: List<SolarStation> = emptyList(),
    val forecasts: List<SolarForecast> = emptyList(),
    val selectedStation: SolarStation? = null,
    val message: String? = null,  // повідомлення про помилку для Snackbar
)

class SolarViewModel(private val repository: SolarRepository) : ViewModel() {

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state.asStateFlow()

    fun login(login: String, password: String) {
        _state.update { it.copy(loading = true) }
        viewModelScope.launch {
            when (val res = repository.login(login, password)) {
                is NetworkResult.Success -> {
                    _state.update { it.copy(loading = false, authorized = true) }
                    loadStations()
                }
                is NetworkResult.Error ->
                    _state.update { it.copy(loading = false, message = res.message) }
            }
        }
    }

    fun loadStations() {
        _state.update { it.copy(loading = true) }
        viewModelScope.launch {
            when (val res = repository.getStations()) {
                is NetworkResult.Success ->
                    _state.update { it.copy(loading = false, stations = res.data) }
                is NetworkResult.Error ->
                    _state.update { it.copy(loading = false, message = res.message) }
            }
        }
    }

    fun loadForecasts(station: SolarStation) {
        _state.update { it.copy(loading = true, selectedStation = station) }
        viewModelScope.launch {
            when (val res = repository.getForecasts(station.id)) {
                is NetworkResult.Success ->
                    _state.update { it.copy(loading = false, forecasts = res.data) }
                is NetworkResult.Error ->
                    _state.update { it.copy(loading = false, message = res.message) }
            }
        }
    }

    fun clearForecasts() = _state.update { it.copy(selectedStation = null, forecasts = emptyList()) }

    fun messageShown() = _state.update { it.copy(message = null) }
}
