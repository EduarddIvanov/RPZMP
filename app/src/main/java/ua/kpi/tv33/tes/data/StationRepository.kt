package ua.kpi.tv33.tes.data

import kotlinx.coroutines.flow.Flow

// Проміжний шар між ViewModel і DAO
class StationRepository(private val dao: StationDao) {

    val readings: Flow<List<StationReading>> = dao.observeAll()

    suspend fun add(reading: StationReading) = dao.insert(reading)

    suspend fun remove(reading: StationReading) = dao.delete(reading)

    suspend fun clearAll() = dao.clear()
}
