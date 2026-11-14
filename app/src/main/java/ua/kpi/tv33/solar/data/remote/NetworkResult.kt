package ua.kpi.tv33.solar.data.remote

// Узагальнений результат мережевої операції. Відокремлює успіх від типів помилок,
// щоб ViewModel і UI могли реагувати без прямої залежності від Retrofit.
sealed class NetworkResult<out T> {
    data class Success<T>(val data: T) : NetworkResult<T>()
    data class Error(val type: ErrorType, val message: String) : NetworkResult<Nothing>()
}

enum class ErrorType {
    NO_CONNECTION,   // немає інтернету
    TIMEOUT,         // перевищено час очікування
    UNAUTHORIZED,    // недійсний або відсутній токен (401/403)
    NOT_FOUND,       // ресурс не знайдено (404)
    SERVER,          // помилка сервера (5xx)
    UNKNOWN,         // інша помилка
}
