package ua.kpi.tv33.solar.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.kpi.tv33.solar.data.LocationProvider
import ua.kpi.tv33.solar.data.SolarRepository
import ua.kpi.tv33.solar.data.model.SolarForecast
import ua.kpi.tv33.solar.data.model.SolarStation
import ua.kpi.tv33.solar.data.model.SortOrder
import ua.kpi.tv33.solar.data.remote.NetworkResult

data class UiState(
    val loading: Boolean = false,
    val authorized: Boolean = false,
    val forecasts: List<SolarForecast> = emptyList(),
    val selectedStation: SolarStation? = null,
    val myLocation: Pair<Double, Double>? = null,
    val message: String? = null,
)

class SolarViewModel(
    private val repository: SolarRepository,
    private val location: LocationProvider,
) : ViewModel() {

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state

    // окремі потоки для списку станцій, рядка пошуку та порядку сортування
    private val stations = MutableStateFlow<List<SolarStation>>(emptyList())
    val query = MutableStateFlow("")
    val sort = MutableStateFlow(SortOrder.NAME)

    // похідний потік: пошук + сортування обчислюються реактивно через combine.
    // Будь-яка зміна запиту, порядку або списку автоматично оновлює результат.
    val visibleStations: StateFlow<List<SolarStation>> =
        combine(stations, query, sort) { list, q, order ->
            val filtered = if (q.isBlank()) list
            else list.filter {
                it.name.contains(q, true) || it.location.contains(q, true)
            }
            when (order) {
                SortOrder.NAME -> filtered.sortedBy { it.name }
                SortOrder.CAPACITY_DESC -> filtered.sortedByDescending { it.capacityKw }
                SortOrder.CAPACITY_ASC -> filtered.sortedBy { it.capacityKw }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun login(login: String, password: String) {
        _state.update { it.copy(loading = true) }
        viewModelScope.launch {
            when (val res = repository.login(login, password)) {
                is NetworkResult.Success -> { _state.update { it.copy(loading = false, authorized = true) }; loadStations() }
                is NetworkResult.Error -> _state.update { it.copy(loading = false, message = res.message) }
            }
        }
    }

    fun loadStations() {
        _state.update { it.copy(loading = true) }
        viewModelScope.launch {
            when (val res = repository.getStations()) {
                is NetworkResult.Success -> { stations.value = res.data; _state.update { it.copy(loading = false) } }
                is NetworkResult.Error -> _state.update { it.copy(loading = false, message = res.message) }
            }
        }
    }

    fun loadForecasts(station: SolarStation) {
        _state.update { it.copy(loading = true, selectedStation = station) }
        viewModelScope.launch {
            when (val res = repository.getForecasts(station.id)) {
                is NetworkResult.Success -> _state.update { it.copy(loading = false, forecasts = res.data) }
                is NetworkResult.Error -> _state.update { it.copy(loading = false, message = res.message) }
            }
        }
    }

    fun requestLocation() {
        viewModelScope.launch {
            val loc = location.current()
            if (loc == null) _state.update { it.copy(message = "Не вдалося отримати місцезнаходження") }
            else _state.update { it.copy(myLocation = loc) }
        }
    }

    fun setQuery(q: String) { query.value = q }
    fun setSort(order: SortOrder) { sort.value = order }
    fun back() = _state.update { it.copy(selectedStation = null, forecasts = emptyList()) }
    fun messageShown() = _state.update { it.copy(message = null) }
}
