package ua.kpi.tv33.tes.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StationDao {

    // Реактивний список записів - UI оновлюється автоматично
    @Query("SELECT * FROM readings ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<StationReading>>

    @Insert
    suspend fun insert(reading: StationReading): Long

    @Delete
    suspend fun delete(reading: StationReading)

    @Query("DELETE FROM readings")
    suspend fun clear()
}
