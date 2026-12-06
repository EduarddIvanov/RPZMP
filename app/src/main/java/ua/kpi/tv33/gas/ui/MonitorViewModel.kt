package ua.kpi.tv33.gas.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.kpi.tv33.gas.data.AlertEntry
import ua.kpi.tv33.gas.data.Notifier
import ua.kpi.tv33.gas.data.Reading
import ua.kpi.tv33.gas.data.SensorSource
import ua.kpi.tv33.gas.data.SensorType
import ua.kpi.tv33.gas.data.SortMode
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val HISTORY_SIZE = 60

data class MonitorState(
    val latest: Map<SensorType, Float> = emptyMap(),
    val history: Map<SensorType, List<Float>> = emptyMap(),
    val selected: Set<SensorType> = SensorType.values().toSet(),
    val limits: Map<SensorType, Float> = SensorType.values().associateWith { it.defaultLimit },
    val alerts: List<AlertEntry> = emptyList(),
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

    fun isAlarm(type: SensorType): Boolean = (latest[type] ?: 0f) > (limits[type] ?: type.defaultLimit)

    // фільтрація за вибором, станом і діапазоном, потім сортування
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

class MonitorViewModel(app: Application) : AndroidViewModel(app) {

    private val notifier = Notifier(app)
    private val _state = MutableStateFlow(MonitorState())
    val state: StateFlow<MonitorState> = _state.asStateFlow()

    private val lastUpdate = mutableMapOf<SensorType, Long>()
    private val lastAlert = mutableMapOf<SensorType, Long>()
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())

    init {
        viewModelScope.launch {
            SensorSource(app).readings().collect { onReading(it) }
        }
    }

    private fun onReading(r: Reading) {
        val now = System.currentTimeMillis()
        // датчики телефону шлють дані дуже часто, тому обмежуємо частоту оновлення
        if (now - (lastUpdate[r.type] ?: 0L) < 250) return
        lastUpdate[r.type] = now

        _state.update { s ->
            val old = s.history[r.type].orEmpty()
            val list = (old + r.value).takeLast(HISTORY_SIZE)
            s.copy(
                latest = s.latest + (r.type to r.value),
                history = s.history + (r.type to list),
                vector = if (r.type == SensorType.VIBRATION) r.x to r.y else s.vector
            )
        }
        checkLimit(r, now)
    }

    private fun checkLimit(r: Reading, now: Long) {
        val limit = _state.value.limits[r.type] ?: return
        if (r.value <= limit || now - (lastAlert[r.type] ?: 0L) < 10_000) return
        lastAlert[r.type] = now
        notifier.alert(r.type, r.value, limit)
        val entry = AlertEntry(timeFormat.format(Date(now)), r.type, r.value, limit)
        _state.update { it.copy(alerts = (listOf(entry) + it.alerts).take(30)) }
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
    fun clearAlerts() = _state.update { it.copy(alerts = emptyList()) }
}
