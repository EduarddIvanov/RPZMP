package ua.kpi.tv33.tes

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import ua.kpi.tv33.tes.data.TesRepository
import ua.kpi.tv33.tes.data.local.AlarmDao
import ua.kpi.tv33.tes.data.local.AlarmEntity
import ua.kpi.tv33.tes.data.local.ReadingDao
import ua.kpi.tv33.tes.data.local.ReadingEntity
import ua.kpi.tv33.tes.data.remote.FakeApiService
import ua.kpi.tv33.tes.data.remote.RemoteDataSource
import ua.kpi.tv33.tes.data.sensor.AlarmNotifier
import ua.kpi.tv33.tes.data.sensor.SensorType

// DAO в пам'яті замість Room, щоб тести йшли на JVM без емулятора
class InMemoryReadingDao : ReadingDao {
    val items = MutableStateFlow<List<ReadingEntity>>(emptyList())
    private var nextId = 1L

    override fun observeAll(): Flow<List<ReadingEntity>> = items
    override suspend fun insert(reading: ReadingEntity): Long {
        val id = nextId++
        items.update { listOf(reading.copy(id = id)) + it }
        return id
    }
    override suspend fun delete(reading: ReadingEntity) = items.update { l -> l.filter { it.id != reading.id } }
    override suspend fun clear() { items.value = emptyList() }
}

class InMemoryAlarmDao : AlarmDao {
    val items = MutableStateFlow<List<AlarmEntity>>(emptyList())
    private var nextId = 1L

    override fun observeAll(): Flow<List<AlarmEntity>> = items
    override suspend fun insert(alarm: AlarmEntity): Long {
        val id = nextId++
        items.update { listOf(alarm.copy(id = id)) + it }
        return id
    }
    override suspend fun clear() { items.value = emptyList() }
}

class RecordingNotifier : AlarmNotifier {
    val calls = mutableListOf<SensorType>()
    override fun notify(type: SensorType, value: Float, limit: Float) {
        calls += type
    }
}

fun testRepository(
    failureRate: Double = 0.0,
    online: Boolean = true,
    readingDao: ReadingDao = InMemoryReadingDao(),
    alarmDao: AlarmDao = InMemoryAlarmDao()
) = TesRepository(RemoteDataSource(FakeApiService(failureRate), online = { online }), readingDao, alarmDao)
