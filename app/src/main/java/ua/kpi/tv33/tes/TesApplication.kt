package ua.kpi.tv33.tes

import android.app.Application
import ua.kpi.tv33.tes.data.AppDatabase
import ua.kpi.tv33.tes.data.StationRepository

// Створює базу та репозиторій на рівні застосунку
class TesApplication : Application() {

    val repository: StationRepository by lazy {
        StationRepository(AppDatabase.getInstance(this).stationDao())
    }
}
