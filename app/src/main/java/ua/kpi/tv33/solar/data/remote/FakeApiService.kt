package ua.kpi.tv33.solar.data.remote

import com.google.gson.Gson
import kotlinx.coroutines.delay
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response
import ua.kpi.tv33.solar.data.model.AuthResponse
import ua.kpi.tv33.solar.data.model.LoginRequest
import ua.kpi.tv33.solar.data.model.SolarForecast
import ua.kpi.tv33.solar.data.model.SolarStation
import kotlin.random.Random

// Імітація REST API без реального сервера. Повертає ті самі типи Response,
// що й справжній Retrofit-сервіс, тому решта коду про неї нічого не знає.
// Логін "admin"/"admin" повертає токен, інші дані - помилку 401.
class FakeApiService : SolarApiService {

    private val gson = Gson()

    private val stations = listOf(
        SolarStation(1, "СЕС Південна", "Одеська область", 120.0),
        SolarStation(2, "СЕС Степова", "Херсонська область", 85.5),
        SolarStation(3, "СЕС Сонячна Долина", "Запорізька область", 210.0),
    )

    override suspend fun login(body: LoginRequest): Response<AuthResponse> {
        delay(300)
        return if (body.login == "admin" && body.password == "admin") {
            Response.success(AuthResponse(token = "jwt-token-${Random.nextInt(1000, 9999)}", role = "admin"))
        } else {
            errorResponse(401, "Невірний логін або пароль")
        }
    }

    override suspend fun getStations(token: String): Response<List<SolarStation>> {
        delay(300)
        if (token.isBlank()) return errorResponse(401, "Відсутній токен")
        return Response.success(stations)
    }

    override suspend fun getForecasts(token: String, stationId: Int): Response<List<SolarForecast>> {
        delay(300)
        if (token.isBlank()) return errorResponse(401, "Відсутній токен")
        if (stations.none { it.id == stationId }) return errorResponse(404, "Станцію не знайдено")
        val list = (1..5).map { d ->
            SolarForecast(
                id = stationId * 10 + d,
                stationId = stationId,
                date = "2026-11-%02d".format(d + 13),
                predictedKw = Random.nextDouble(20.0, 200.0),
                temperature = Random.nextDouble(-5.0, 30.0),
                cloudCover = Random.nextInt(0, 100),
            )
        }
        return Response.success(list)
    }

    private fun <T> errorResponse(code: Int, message: String): Response<T> {
        val json = gson.toJson(mapOf("error" to message))
        return Response.error(code, json.toResponseBody("application/json".toMediaType()))
    }
}
