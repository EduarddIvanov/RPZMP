package ua.kpi.tv33.tes.data

import kotlinx.coroutines.flow.Flow
import ua.kpi.tv33.tes.data.local.AlarmDao
import ua.kpi.tv33.tes.data.local.AlarmEntity
import ua.kpi.tv33.tes.data.local.ReadingDao
import ua.kpi.tv33.tes.data.local.ReadingEntity
import ua.kpi.tv33.tes.data.remote.ErrorType
import ua.kpi.tv33.tes.data.remote.NetworkResult
import ua.kpi.tv33.tes.data.remote.RemoteDataSource
import ua.kpi.tv33.tes.data.remote.model.PowerUnit

// Єдина точка доступу до даних: сервер (енергоблоки, вхід) і Room (журнал, аварії)
class TesRepository(
    private val remote: RemoteDataSource,
    private val readingDao: ReadingDao,
    private val alarmDao: AlarmDao
) {
    var token: String? = null
        private set

    val isLoggedIn: Boolean get() = token != null

    // останній успішний список блоків, щоб показати його при помилці мережі
    private var cachedUnits: List<PowerUnit> = emptyList()

    suspend fun login(login: String, password: String): NetworkResult<Unit> =
        when (val r = remote.login(login.trim(), password)) {
            is NetworkResult.Success -> {
                token = r.data.token
                NetworkResult.Success(Unit)
            }
            is NetworkResult.Error -> r
        }

    fun logout() {
        token = null
        cachedUnits = emptyList()
    }

    suspend fun getUnits(): NetworkResult<List<PowerUnit>> {
        val t = token ?: return NetworkResult.Error(ErrorType.UNAUTHORIZED, "Потрібно увійти в систему")
        val r = remote.getUnits(t)
        if (r is NetworkResult.Success) cachedUnits = r.data
        return r
    }

    fun lastUnits(): List<PowerUnit> = cachedUnits

    fun readings(): Flow<List<ReadingEntity>> = readingDao.observeAll()
    suspend fun addReading(reading: ReadingEntity) = readingDao.insert(reading)
    suspend fun deleteReading(reading: ReadingEntity) = readingDao.delete(reading)

    fun alarms(): Flow<List<AlarmEntity>> = alarmDao.observeAll()
    suspend fun addAlarm(alarm: AlarmEntity) = alarmDao.insert(alarm)
    suspend fun clearAlarms() = alarmDao.clear()
}
