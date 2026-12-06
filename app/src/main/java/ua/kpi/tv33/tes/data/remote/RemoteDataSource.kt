package ua.kpi.tv33.tes.data.remote

import kotlinx.coroutines.delay
import retrofit2.Response
import ua.kpi.tv33.tes.data.remote.model.AuthResponse
import ua.kpi.tv33.tes.data.remote.model.LoginRequest
import ua.kpi.tv33.tes.data.remote.model.PowerUnit
import java.io.IOException
import java.net.SocketTimeoutException

// Усі запити йдуть через safeCall: перевірка мережі, мапінг HTTP-кодів, повтор при збоях
class RemoteDataSource(
    private val api: TesApiService,
    private val retries: Int = 2,
    private val online: () -> Boolean = { true }
) {
    suspend fun login(login: String, password: String): NetworkResult<AuthResponse> =
        safeCall { api.login(LoginRequest(login, password)) }

    suspend fun getUnits(token: String): NetworkResult<List<PowerUnit>> =
        safeCall { api.getUnits(token) }

    private suspend fun <T> safeCall(block: suspend () -> Response<T>): NetworkResult<T> {
        if (!online()) return NetworkResult.Error(ErrorType.NO_CONNECTION, "Немає підключення до мережі")

        var attempt = 0
        while (true) {
            try {
                val response = block()
                if (response.isSuccessful) {
                    val body = response.body()
                        ?: return NetworkResult.Error(ErrorType.UNKNOWN, "Порожня відповідь сервера")
                    return NetworkResult.Success(body)
                }
                // 5xx вважаємо тимчасовою помилкою і пробуємо ще раз
                if (response.code() >= 500 && attempt++ < retries) {
                    delay(300L * attempt)
                    continue
                }
                return mapHttpError(response.code())
            } catch (e: SocketTimeoutException) {
                if (attempt++ < retries) {
                    delay(300L * attempt)
                    continue
                }
                return NetworkResult.Error(ErrorType.TIMEOUT, "Перевищено час очікування")
            } catch (e: IOException) {
                if (attempt++ < retries) {
                    delay(300L * attempt)
                    continue
                }
                return NetworkResult.Error(ErrorType.NO_CONNECTION, "Помилка з'єднання з сервером")
            }
        }
    }

    private fun mapHttpError(code: Int): NetworkResult.Error = when (code) {
        401, 403 -> NetworkResult.Error(ErrorType.UNAUTHORIZED, "Невірний логін або пароль")
        404 -> NetworkResult.Error(ErrorType.NOT_FOUND, "Ресурс не знайдено")
        in 500..599 -> NetworkResult.Error(ErrorType.SERVER, "Помилка сервера ($code)")
        else -> NetworkResult.Error(ErrorType.UNKNOWN, "HTTP-помилка $code")
    }
}
