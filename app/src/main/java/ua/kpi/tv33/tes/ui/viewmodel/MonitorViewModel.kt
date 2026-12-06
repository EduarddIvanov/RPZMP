package ua.kpi.tv33.tes.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.kpi.tv33.tes.data.TesRepository
import ua.kpi.tv33.tes.data.local.AlarmEntity
import ua.kpi.tv33.tes.data.sensor.AlarmNotifier
import ua.kpi.tv33.tes.data.sensor.Reading
import ua.kpi.tv33.tes.data.sensor.SensorType
import ua.kpi.tv33.tes.data.sensor.SortMode

private const val HISTORY_SIZE = 60

data class MonitorState(
    val latest: Map<SensorType, Float> = emptyMap(),
    val history: Map<SensorType, List<Float>> = emptyMap(),
    val selected: Set<SensorType> = SensorType.values().toSet(),
    val limits: Map<SensorType, Float> = SensorType.values().associateWith { it.defaultLimit },
    val sort: SortMode = SortMode.NAME,
    val onlyAlarm: Boolean = false,
    val range: ClosedFloatingPointRange<Float> = 0f..1f,
    val vector: Pair<Float, Float> = 0f to 0f,
    val accentIndex: Int = 0,
    val gaugeScale: Float = 1f
) {
    fun ratio(type: SensorType): Float {
        val v = latest[type] ?: return 0f
        return ((v - type.min) / (type.max - type.min)).coerceIn(0f, 1f)
    }

    fun isAlarm(type: SensorType): Boolean = (latest[type] ?: type.min) > (limits[type] ?: type.defaultLimit)

    fun visible(): List<SensorType> {
        val filtered = SensorType.values().filter {
            it in selected && ratio(it) in range && (!onlyAlarm || isAlarm(it))
        }
        return when (sort) {
            SortMode.NAME -> filtered.sortedBy { it.title }
            SortMode.VALUE -> filtered.sortedByDescending { latest[it] ?: 0f }
            SortMode.LOAD -> filtered.sortedByDescending { ratio(it) }
        }
    }
}

class MonitorViewModel(
    readings: Flow<Reading>,
    private val notifier: AlarmNotifier,
    private val repository: TesRepository,
    private val now: () -> Long = System::currentTimeMillis
) : ViewModel() {

    private val _state = MutableStateFlow(MonitorState())
    val state: StateFlow<MonitorState> = _state.asStateFlow()

    private val lastUpdate = mutableMapOf<SensorType, Long>()
    private val lastAlert = mutableMapOf<SensorType, Long>()

    init {
        viewModelScope.launch { readings.collect { onReading(it) } }
    }

    fun onReading(r: Reading) {
        val t = now()
        // апаратні датчики шлють події дуже часто, обмежуємо оновлення до 4 на секунду
        if (lastUpdate[r.type]?.let { t - it < 250 } == true) return
        lastUpdate[r.type] = t

        _state.update { s ->
            val list = (s.history[r.type].orEmpty() + r.value).takeLast(HISTORY_SIZE)
            s.copy(
                latest = s.latest + (r.type to r.value),
                history = s.history + (r.type to list),
                vector = if (r.type == SensorType.VIBRATION) r.x to r.y else s.vector
            )
        }
        checkLimit(r, t)
    }

    private fun checkLimit(r: Reading, t: Long) {
        val limit = _state.value.limits[r.type] ?: return
        // одне сповіщення на датчик не частіше ніж раз на 10 секунд
        if (r.value <= limit || lastAlert[r.type]?.let { t - it < 10_000 } == true) return
        lastAlert[r.type] = t
        notifier.notify(r.type, r.value, limit)
        viewModelScope.launch {
            repository.addAlarm(AlarmEntity(timestamp = t, sensor = r.type.title, value = r.value, limit = limit, unit = r.type.unit))
        }
    }

    fun toggle(type: SensorType) = _state.update {
        it.copy(selected = if (type in it.selected) it.selected - type else it.selected + type)
    }

    fun setLimit(type: SensorType, value: Float) = _state.update { it.copy(limits = it.limits + (type to value)) }
    fun setSort(mode: SortMode) = _state.update { it.copy(sort = mode) }
    fun setOnlyAlarm(v: Boolean) = _state.update { it.copy(onlyAlarm = v) }
    fun setRange(r: ClosedFloatingPointRange<Float>) = _state.update { it.copy(range = r) }
    fun nextAccent() = _state.update { it.copy(accentIndex = (it.accentIndex + 1) % 4) }
    fun setScale(v: Float) = _state.update { it.copy(gaugeScale = v) }
}
