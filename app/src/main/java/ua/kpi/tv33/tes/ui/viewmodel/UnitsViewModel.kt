package ua.kpi.tv33.tes.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.kpi.tv33.tes.data.TesRepository
import ua.kpi.tv33.tes.data.remote.NetworkResult
import ua.kpi.tv33.tes.data.remote.model.PowerUnit
import ua.kpi.tv33.tes.data.remote.model.UnitStatus

enum class UnitSort(val label: String) {
    NAME("Назва"),
    CAPACITY("Потужність"),
    LOAD("Завантаження")
}

data class UnitsState(
    val loading: Boolean = false,
    val error: String? = null,
    val units: List<PowerUnit> = emptyList()
)

class UnitsViewModel(private val repository: TesRepository) : ViewModel() {

    private val _state = MutableStateFlow(UnitsState())
    val state: StateFlow<UnitsState> = _state.asStateFlow()

    val query = MutableStateFlow("")
    val sort = MutableStateFlow(UnitSort.NAME)
    val status = MutableStateFlow<UnitStatus?>(null)

    // список перераховується при зміні даних, пошуку, сортування або фільтра
    val visible: StateFlow<List<PowerUnit>> =
        combine(_state, query, sort, status) { s, q, srt, st -> filterUnits(s.units, q, srt, st) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // сумарні показники по блоках, що зараз видно у списку
    val totals: StateFlow<Pair<Double, Double>> =
        visible.map { list -> list.sumOf { it.loadMw } to list.sumOf { it.capacityMw } }
            .stateIn(viewModelScope, SharingStarted.Eagerly, 0.0 to 0.0)

    init {
        refresh()
    }

    fun refresh() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val r = repository.getUnits()) {
                is NetworkResult.Success -> _state.value = UnitsState(units = r.data)
                // при помилці лишаємо останні отримані дані
                is NetworkResult.Error -> _state.value = UnitsState(error = r.message, units = repository.lastUnits())
            }
        }
    }

    companion object {
        fun filterUnits(units: List<PowerUnit>, query: String, sort: UnitSort, status: UnitStatus?): List<PowerUnit> {
            val q = query.trim().lowercase()
            val filtered = units.filter {
                (status == null || it.status == status) &&
                    (q.isEmpty() || it.name.lowercase().contains(q) || it.type.lowercase().contains(q))
            }
            return when (sort) {
                UnitSort.NAME -> filtered.sortedBy { it.name }
                UnitSort.CAPACITY -> filtered.sortedByDescending { it.capacityMw }
                UnitSort.LOAD -> filtered.sortedByDescending { it.loadPercent }
            }
        }
    }
}
