package ua.kpi.tv33.solar.data.model

import com.google.gson.annotations.SerializedName

// Сонячна електростанція. Має координати для відображення на мапі (ЛР4).
data class SolarStation(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String,
    @SerializedName("location") val location: String,
    @SerializedName("capacityKw") val capacityKw: Double,
    @SerializedName("lat") val lat: Double,
    @SerializedName("lon") val lon: Double,
)

data class SolarForecast(
    @SerializedName("id") val id: Int,
    @SerializedName("stationId") val stationId: Int,
    @SerializedName("date") val date: String,
    @SerializedName("predictedKw") val predictedKw: Double,
    @SerializedName("temperature") val temperature: Double,
    @SerializedName("cloudCover") val cloudCover: Int,
)

data class LoginRequest(val login: String, val password: String)

data class AuthResponse(
    @SerializedName("token") val token: String,
    @SerializedName("role") val role: String,
)

// Критерії сортування станцій (ЛР4).
enum class SortOrder { NAME, CAPACITY_DESC, CAPACITY_ASC }
