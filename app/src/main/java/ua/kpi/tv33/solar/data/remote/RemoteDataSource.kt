package ua.kpi.tv33.solar.data.remote

import kotlinx.coroutines.delay
import retrofit2.Response
import ua.kpi.tv33.solar.data.model.AuthResponse
import ua.kpi.tv33.solar.data.model.LoginRequest
import ua.kpi.tv33.solar.data.model.SolarForecast
import ua.kpi.tv33.solar.data.model.SolarStation
import java.io.IOException
import java.net.SocketTimeoutException

// Віддалене джерело даних: звертається до REST API через Retrofit.
// Усі виклики проходять через safeCall, що централізовано обробляє помилки,
// мапить HTTP-коди на типи помилок і виконує повторні спроби (retry).
class RemoteDataSource(
    private val api: SolarApiService,
    private val online: () -> Boolean,
) {
    suspend fun login(login: String, password: String): NetworkResult<AuthResponse> =
        safeCall { api.login(LoginRequest(login, password)) }

    suspend fun getStations(token: String): NetworkResult<List<SolarStation>> =
        safeCall { api.getStations(token) }

    suspend fun getForecasts(token: String, stationId: Int): NetworkResult<List<SolarForecast>> =
        safeCall { api.getForecasts(token, stationId) }

    private suspend fun <T> safeCall(
        retries: Int = 2,
        block: suspend () -> Response<T>,
    ): NetworkResult<T> {
        if (!online()) {
            val msg = "Немає підключення до мережі"
            ErrorLogger.log(msg)
            return NetworkResult.Error(ErrorType.NO_CONNECTION, msg)
        }
        var attempt = 0
        while (true) {
            try {
                val response = block()
                if (response.isSuccessful) {
                    val body = response.body()
                        ?: return NetworkResult.Error(ErrorType.UNKNOWN, "Порожня відповідь сервера")
                    return NetworkResult.Success(body)
                }
                return mapHttpError(response.code())
            } catch (e: SocketTimeoutException) {
                // таймаут вважається тимчасовою помилкою - повторюємо запит
                if (attempt++ < retries) {
                    delay(500L * attempt)
                    continue
                }
                return fail(ErrorType.TIMEOUT, "Перевищено час очікування відповіді")
            } catch (e: IOException) {
                if (attempt++ < retries) {
                    delay(500L * attempt)
                    continue
                }
                return fail(ErrorType.NO_CONNECTION, "Помилка зʼєднання з сервером")
            } catch (e: Exception) {
                return fail(ErrorType.UNKNOWN, e.message ?: "Невідома помилка")
            }
        }
    }

    private fun mapHttpError(code: Int): NetworkResult.Error = when (code) {
        401, 403 -> fail(ErrorType.UNAUTHORIZED, "Доступ заборонено (код $code)")
        404 -> fail(ErrorType.NOT_FOUND, "Ресурс не знайдено (404)")
        in 500..599 -> fail(ErrorType.SERVER, "Помилка сервера ($code)")
        else -> fail(ErrorType.UNKNOWN, "HTTP-помилка $code")
    }

    private fun fail(type: ErrorType, message: String): NetworkResult.Error {
        ErrorLogger.log(message)
        return NetworkResult.Error(type, message)
    }
}
