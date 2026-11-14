package ua.kpi.tv33.solar.data.model

import com.google.gson.annotations.SerializedName

// Сонячна електростанція. Поля відповідають JSON-відповіді REST API.
data class SolarStation(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("location") val location: String,
    @SerializedName("capacityKw") val capacityKw: Double,
)

// Прогноз виробітку для станції на конкретну дату.
data class SolarForecast(
    @SerializedName("id") val id: Int,
    @SerializedName("stationId") val stationId: Int,
    @SerializedName("date") val date: String,
    @SerializedName("predictedKw") val predictedKw: Double,
    @SerializedName("temperature") val temperature: Double,
    @SerializedName("cloudCover") val cloudCover: Int,
)

// Тіло запиту та відповіді автентифікації (токен-based).
data class LoginRequest(val login: String, val password: String)

data class AuthResponse(
    @SerializedName("token") val token: String,
    @SerializedName("role") val role: String,
)
