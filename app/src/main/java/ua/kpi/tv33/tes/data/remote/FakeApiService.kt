package ua.kpi.tv33.tes.data.remote

import com.google.gson.Gson
import kotlinx.coroutines.delay
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response
import ua.kpi.tv33.tes.data.remote.model.AuthResponse
import ua.kpi.tv33.tes.data.remote.model.LoginRequest
import ua.kpi.tv33.tes.data.remote.model.PowerUnit
import ua.kpi.tv33.tes.data.remote.model.UnitStatus
import kotlin.random.Random

// Імітація сервера станції. Повертає ті самі Response, що й Retrofit,
// тому RemoteDataSource не знає, справжній це сервер чи ні.
// Вхід: operator / 1234. failureRate - імовірність помилки 503 для перевірки обробки помилок.
class FakeApiService(
    private val failureRate: Double = 0.15,
    private val random: Random = Random.Default
) : TesApiService {

    private val gson = Gson()

    private val units = listOf(
        PowerUnit(1, "ГТУ-1", "Газова турбіна", 160.0, 142.0, UnitStatus.RUNNING),
        PowerUnit(2, "ГТУ-2", "Газова турбіна", 160.0, 0.0, UnitStatus.RESERVE),
        PowerUnit(3, "ПТ-1", "Парова турбіна", 110.0, 96.5, UnitStatus.RUNNING),
        PowerUnit(4, "КУ-1", "Котел-утилізатор", 120.0, 101.0, UnitStatus.RUNNING),
        PowerUnit(5, "ГТУ-3", "Газова турбіна", 75.0, 0.0, UnitStatus.REPAIR),
        PowerUnit(6, "ПВК-1", "Піковий водогрійний котел", 58.0, 21.0, UnitStatus.RUNNING)
    )

    override suspend fun login(body: LoginRequest): Response<AuthResponse> {
        delay(400)
        return if (body.login == "operator" && body.password == "1234") {
            Response.success(AuthResponse("token-${random.nextInt(1000, 9999)}", "operator"))
        } else {
            error(401, "Невірний логін або пароль")
        }
    }

    override suspend fun getUnits(token: String): Response<List<PowerUnit>> {
        delay(500)
        if (token.isBlank()) return error(401, "Відсутній токен")
        if (random.nextDouble() < failureRate) return error(503, "Сервер тимчасово недоступний")
        // навантаження блоків, що працюють, трохи змінюється між запитами
        val list = units.map {
            if (it.status == UnitStatus.RUNNING) {
                it.copy(loadMw = (it.loadMw + random.nextDouble(-8.0, 8.0)).coerceIn(0.0, it.capacityMw))
            } else it
        }
        return Response.success(list)
    }

    private fun <T> error(code: Int, message: String): Response<T> {
        val json = gson.toJson(mapOf("error" to message))
        return Response.error(code, json.toResponseBody("application/json".toMediaType()))
    }
}
