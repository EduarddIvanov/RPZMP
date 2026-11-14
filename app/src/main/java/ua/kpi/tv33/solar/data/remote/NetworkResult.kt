package ua.kpi.tv33.solar.data.remote

// Узагальнений результат мережевої операції.
sealed class NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>()
    data class Error(val type: ErrorType, val message: String) : NetworkResult<Nothing>()
}

enum class ErrorType { NO_CONNECTION, TIMEOUT, UNAUTHORIZED, NOT_FOUND, SERVER, UNKNOWN }
