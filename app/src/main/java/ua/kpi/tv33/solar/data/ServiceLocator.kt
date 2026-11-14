package ua.kpi.tv33.solar.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import ua.kpi.tv33.solar.data.local.LocalDataSource
import ua.kpi.tv33.solar.data.remote.FakeApiService
import ua.kpi.tv33.solar.data.remote.RemoteDataSource

// Проста збірка залежностей. Замість реального сервера використовується
// FakeApiService, тож застосунок працює автономно. Щоб підключити справжній
// бекенд, достатньо замінити сервіс на Retrofit.create(SolarApiService::class.java).
object ServiceLocator {

    fun provideRepository(context: Context): SolarRepository {
        val appContext = context.applicationContext
        val api = FakeApiService()
        val remote = RemoteDataSource(api) { isOnline(appContext) }
        return SolarRepository(remote, LocalDataSource())
    }

    private fun isOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return true
        val caps = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
