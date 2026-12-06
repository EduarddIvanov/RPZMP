package ua.kpi.tv33.tes.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Запис оперативного журналу: параметри роботи енергоблоку за годину
@Entity(tableName = "readings")
data class ReadingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val unitName: String,
    val gasFlow: Double,      // м³/год
    val heatValue: Double,    // МДж/м³
    val efficiency: Double,   // %
    val powerMw: Double,
    val co2Tons: Double,
    val note: String = ""
)

// Зафіксоване перевищення порогу датчика
@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val sensor: String,
    val value: Float,
    val limit: Float,
    val unit: String
)
