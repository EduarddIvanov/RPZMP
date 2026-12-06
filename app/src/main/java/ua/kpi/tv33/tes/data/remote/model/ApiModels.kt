package ua.kpi.tv33.tes.data.remote.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val login: String,
    val password: String
)

data class AuthResponse(
    val token: String,
    val role: String
)

// Енергоблок станції (газова турбіна, парова турбіна, котел)
data class PowerUnit(
    val id: Int,
    val name: String,
    val type: String,
    @SerializedName("capacity_mw") val capacityMw: Double,
    @SerializedName("load_mw") val loadMw: Double,
    val status: UnitStatus
) {
    val loadPercent: Double get() = if (capacityMw > 0) loadMw / capacityMw * 100 else 0.0
}

enum class UnitStatus(val title: String) {
    @SerializedName("running") RUNNING("Працює"),
    @SerializedName("reserve") RESERVE("Резерв"),
    @SerializedName("repair") REPAIR("Ремонт")
}
