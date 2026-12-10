package ua.kpi.tv33.gas.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ua.kpi.tv33.gas.data.AlertEntry
import ua.kpi.tv33.gas.data.Attachment
import ua.kpi.tv33.gas.data.AttachmentStore
import ua.kpi.tv33.gas.data.DataExchange
import ua.kpi.tv33.gas.data.DataFormat
import ua.kpi.tv33.gas.data.Notifier
import ua.kpi.tv33.gas.data.PlantObject
import ua.kpi.tv33.gas.data.Reading
import ua.kpi.tv33.gas.data.ReportBuilder
import ua.kpi.tv33.gas.data.ReportData
import ua.kpi.tv33.gas.data.ReportRow
import ua.kpi.tv33.gas.data.ResourceMonitor
import ua.kpi.tv33.gas.data.ResourceSnapshot
import ua.kpi.tv33.gas.data.Sample
import ua.kpi.tv33.gas.data.SensorSource
import ua.kpi.tv33.gas.data.SensorType
import ua.kpi.tv33.gas.data.SortMode
import ua.kpi.tv33.gas.data.statsByType
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val HISTORY_SIZE = 60
private const val LOG_SIZE = 5000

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
    val gaugeScale: Float = 1f,
    // дані CSV/JSON
    val logSize: Int = 0,
    val imported: List<Sample> = emptyList(),
    // фото і документи
    val plantObject: PlantObject = PlantObject.TURBINE,
    val attachments: List<Attachment> = emptyList(),
    // ресурси пристрою
    val resources: ResourceSnapshot? = null,
    val cpuHistory: List<Float> = emptyList(),
    val heapHistory: List<Float> = emptyList(),
    val rxHistory: List<Float> = emptyList(),
    val resourcePeriod: Long = 1000L,
    val autoSave: Boolean = true,
    val manualSave: Boolean = false,
    val message: String? = null
) {
    fun ratio(type: SensorType): Float {
        val v = latest[type] ?: return 0f
        return ((v - type.min) / (type.max - type.min)).coerceIn(0f, 1f)
    }

    fun isAlarm(type: SensorType): Boolean = (latest[type] ?: 0f) > (limits[type] ?: type.defaultLimit)

    // економний режим: вручну або автоматично при низькому заряді без зарядки
    val powerSave: Boolean
        get() {
            val r = resources
            val lowBattery = r != null && r.battery in 0..19 && !r.charging
            return manualSave || (autoSave && lowBattery)
        }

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

@OptIn(ExperimentalCoroutinesApi::class)
class MonitorViewModel(private val app: Application) : AndroidViewModel(app) {
    private val notifier = Notifier(app)
    private val store = AttachmentStore(app)
    private val _state = MutableStateFlow(MonitorState())
    val state: StateFlow<MonitorState> = _state.asStateFlow()

    private val lastUpdate = mutableMapOf<SensorType, Long>()
    private val lastAlert = mutableMapOf<SensorType, Long>()
    private val log = ArrayDeque<Sample>()
    private val period = MutableStateFlow(1000L)
    private var pendingPhoto: File? = null
    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    private val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())

    init {
        viewModelScope.launch {
            SensorSource(app).readings().collect { onReading(it) }
        }
        viewModelScope.launch {
            period.flatMapLatest { ResourceMonitor(app).snapshots(it) }.collect { onResource(it) }
        }
        viewModelScope.launch {
            val list = withContext(Dispatchers.IO) { store.load() }
            _state.update { it.copy(attachments = list) }
        }
    }

    private fun onReading(r: Reading) {
        val now = System.currentTimeMillis()
        // датчики телефону шлють дані дуже часто; в економному режимі оновлюємо ще рідше
        val interval = if (_state.value.powerSave) 1000 else 250
        if (now - (lastUpdate[r.type] ?: 0L) < interval) return
        lastUpdate[r.type] = now

        log.addLast(Sample(now, r.type, r.value))
        if (log.size > LOG_SIZE) log.removeFirst()

        _state.update { s ->
            val old = s.history[r.type].orEmpty()
            val list = (old + r.value).takeLast(HISTORY_SIZE)
            s.copy(
                latest = s.latest + (r.type to r.value),
                history = s.history + (r.type to list),
                vector = if (r.type == SensorType.VIBRATION) r.x to r.y else s.vector,
                logSize = log.size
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

    private fun onResource(r: ResourceSnapshot) = _state.update {
        it.copy(
            resources = r,
            cpuHistory = (it.cpuHistory + r.cpu).takeLast(HISTORY_SIZE),
            heapHistory = (it.heapHistory + r.heapUsedMb).takeLast(HISTORY_SIZE),
            rxHistory = (it.rxHistory + r.rxKbs).takeLast(HISTORY_SIZE)
        )
    }

    // ---- CSV і JSON ----
    fun export(uri: Uri, format: DataFormat) {
        val data = log.toList()
        viewModelScope.launch(Dispatchers.IO) {
            val text = if (format == DataFormat.CSV) DataExchange.toCsv(data)
            else DataExchange.toJson(data, System.currentTimeMillis())
            val ok = runCatching {
                app.contentResolver.openOutputStream(uri)!!.use { it.write(text.toByteArray()) }
            }.isSuccess
            say(if (ok) "Збережено ${data.size} записів (${format.ext})" else "Не вдалося зберегти файл")
        }
    }

    fun importFrom(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val text = runCatching {
                app.contentResolver.openInputStream(uri)!!.use { it.readBytes().toString(Charsets.UTF_8) }
            }.getOrNull()
            if (text == null) {
                say("Не вдалося прочитати файл")
                return@launch
            }
            val res = DataExchange.parse(text)
            _state.update { it.copy(imported = res.samples) }
            say(res.error ?: "Імпортовано ${res.samples.size} записів, пропущено ${res.skipped}")
        }
    }

    fun clearImported() = _state.update { it.copy(imported = emptyList()) }

    // ---- фото і документи ----
    fun setObject(o: PlantObject) = _state.update { it.copy(plantObject = o) }

    fun newPhotoUri(): Uri {
        val file = store.newPhotoFile()
        pendingPhoto = file
        return store.uriOf(file)
    }

    fun photoResult(ok: Boolean) {
        val file = pendingPhoto ?: return
        pendingPhoto = null
        if (!ok) {
            file.delete()
            return
        }
        val obj = _state.value.plantObject
        viewModelScope.launch(Dispatchers.IO) {
            val a = store.addPhoto(file, obj)
            if (a != null) _state.update { it.copy(attachments = it.attachments + a) }
            say(if (a != null) "Фото додано" else "Фото не збережено")
        }
    }

    fun addDocument(uri: Uri) {
        val obj = _state.value.plantObject
        viewModelScope.launch(Dispatchers.IO) {
            val a = runCatching { store.addDocument(uri, obj) }.getOrNull()
            if (a != null) _state.update { it.copy(attachments = it.attachments + a) }
            say(if (a != null) "Документ додано" else "Документ не збережено")
        }
    }

    fun deleteAttachment(a: Attachment) {
        viewModelScope.launch(Dispatchers.IO) {
            store.delete(a)
            _state.update { s -> s.copy(attachments = s.attachments.filter { it.id != a.id }) }
        }
    }

    suspend fun thumbnail(a: Attachment): ImageBitmap? =
        withContext(Dispatchers.IO) { store.thumbnail(a)?.asImageBitmap() }

    fun openIntent(a: Attachment): Intent {
        val uri = store.uriOf(store.fileOf(a))
        val mime = app.contentResolver.getType(uri) ?: "*/*"
        return Intent(Intent.ACTION_VIEW).setDataAndType(uri, mime).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    // ---- PDF-звіт ----
    fun savePdf(uri: Uri) {
        val s = _state.value
        val stats = log.toList().statsByType()
        val data = ReportData(
            generatedAt = dateFormat.format(Date()),
            rows = SensorType.values().map {
                ReportRow(it, s.latest[it], stats[it], s.limits[it] ?: it.defaultLimit, s.history[it].orEmpty())
            },
            alerts = s.alerts,
            attachments = s.attachments.groupingBy { it.obj }.eachCount(),
            samplesCount = s.logSize
        )
        viewModelScope.launch(Dispatchers.IO) {
            val ok = runCatching {
                app.contentResolver.openOutputStream(uri)!!.use { ReportBuilder.write(data, it) }
            }.isSuccess
            say(if (ok) "PDF-звіт збережено" else "Не вдалося створити PDF")
        }
    }

    // ---- налаштування і стан інтерфейсу ----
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
    fun setManualSave(v: Boolean) = _state.update { it.copy(manualSave = v) }
    fun setAutoSave(v: Boolean) = _state.update { it.copy(autoSave = v) }

    fun setResourcePeriod(ms: Long) {
        period.value = ms
        _state.update { it.copy(resourcePeriod = ms) }
    }

    fun say(text: String) = _state.update { it.copy(message = text) }
    fun clearMessage() = _state.update { it.copy(message = null) }
}
