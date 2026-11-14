package ua.kpi.tv33.solar.data

import ua.kpi.tv33.solar.data.local.LocalDataSource
import ua.kpi.tv33.solar.data.model.SolarForecast
import ua.kpi.tv33.solar.data.model.SolarStation
import ua.kpi.tv33.solar.data.remote.ErrorType
import ua.kpi.tv33.solar.data.remote.NetworkResult
import ua.kpi.tv33.solar.data.remote.RemoteDataSource

// Repository поєднує віддалене і локальне джерела та зберігає токен.
class SolarRepository(
    private val remote: RemoteDataSource,
    private val local: LocalDataSource,
) {
    private var token: String? = null

    suspend fun login(login: String, password: String): NetworkResult<Unit> =
        when (val res = remote.login(login, password)) {
            is NetworkResult.Success -> { token = "Bearer ${res.data.token}"; NetworkResult.Success(Unit) }
            is NetworkResult.Error -> res
        }

    suspend fun getStations(): NetworkResult<List<SolarStation>> {
        val auth = token ?: return NetworkResult.Error(ErrorType.UNAUTHORIZED, "Потрібна авторизація")
        return when (val res = remote.getStations(auth)) {
            is NetworkResult.Success -> { local.saveStations(res.data); res }
            is NetworkResult.Error -> if (local.hasStations()) NetworkResult.Success(local.stations()) else res
        }
    }

    suspend fun getForecasts(stationId: Int): NetworkResult<List<SolarForecast>> {
        val auth = token ?: return NetworkResult.Error(ErrorType.UNAUTHORIZED, "Потрібна авторизація")
        return when (val res = remote.getForecasts(auth, stationId)) {
            is NetworkResult.Success -> { local.saveForecasts(stationId, res.data); res }
            is NetworkResult.Error -> {
                val cached = local.forecasts(stationId)
                if (cached.isNotEmpty()) NetworkResult.Success(cached) else res
            }
        }
    }
}
