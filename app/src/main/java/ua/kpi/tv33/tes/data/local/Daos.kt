package ua.kpi.tv33.tes.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingDao {
    @Query("SELECT * FROM readings ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<ReadingEntity>>

    @Insert
    suspend fun insert(reading: ReadingEntity): Long

    @Delete
    suspend fun delete(reading: ReadingEntity)

    @Query("DELETE FROM readings")
    suspend fun clear()
}

@Dao
interface AlarmDao {
    @Query("SELECT * FROM alarms ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<AlarmEntity>>

    @Insert
    suspend fun insert(alarm: AlarmEntity): Long

    @Query("DELETE FROM alarms")
    suspend fun clear()
}
