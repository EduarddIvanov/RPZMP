package ua.kpi.tv33.tes

import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import ua.kpi.tv33.tes.data.TesRepository
import ua.kpi.tv33.tes.data.local.AppDatabase
import ua.kpi.tv33.tes.data.remote.FakeApiService
import ua.kpi.tv33.tes.data.remote.RemoteDataSource
import ua.kpi.tv33.tes.data.sensor.Notifier
import ua.kpi.tv33.tes.data.sensor.SensorSource

// Ручна збірка залежностей. Для справжнього сервера FakeApiService
// замінюється на Retrofit.Builder()...create(TesApiService::class.java)
class AppContainer(context: Context) {
    private val db = AppDatabase.getInstance(context)
    private val remote = RemoteDataSource(FakeApiService()) { isOnline(context) }

    val repository = TesRepository(remote, db.readingDao(), db.alarmDao())
    val sensorSource = SensorSource(context)
    val notifier = Notifier(context)

    private fun isOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return true
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}

class TesApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
