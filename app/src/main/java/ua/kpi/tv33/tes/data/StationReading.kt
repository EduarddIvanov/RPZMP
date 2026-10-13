package ua.kpi.tv33.tes.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// Запис параметрів роботи ТЕЦ, збережений у локальній базі
@Entity(tableName = "readings")
data class StationReading(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val stationName: String,
    val gasFlow: Double,      // витрата газу, тис. м³/год
    val heatValue: Double,    // теплотворність, МДж/м³
    val efficiency: Double,   // ККД, %
    val power: Double,        // обчислена потужність, МВт
    val createdAt: Long = System.currentTimeMillis()
)
