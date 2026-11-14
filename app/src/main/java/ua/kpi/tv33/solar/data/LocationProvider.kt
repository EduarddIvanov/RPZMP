package ua.kpi.tv33.solar.data

import android.annotation.SuppressLint
import android.content.Context
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.tasks.await

// Отримання поточних координат пристрою через GPS (FusedLocationProvider).
class LocationProvider(context: Context) {
    private val client = LocationServices.getFusedLocationProviderClient(context.applicationContext)

    // Дозвіл перевіряється на рівні UI; тут припускаємо, що він уже наданий.
    @SuppressLint("MissingPermission")
    suspend fun current(): Pair<Double, Double>? {
        val loc = client.lastLocation.await() ?: return null
        return loc.latitude to loc.longitude
    }
}
