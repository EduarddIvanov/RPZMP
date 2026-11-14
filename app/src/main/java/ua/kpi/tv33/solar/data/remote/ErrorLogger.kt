package ua.kpi.tv33.solar.data.remote

import android.util.Log

// Централізований журнал помилок. У реальному застосунку писав би у файл,
// тут - у Logcat, що достатньо для демонстрації реєстрації помилок.
object ErrorLogger {
    private const val TAG = "SolarError"
    private val history = mutableListOf<String>()

    fun log(message: String) {
        history.add(message)
        Log.e(TAG, message)
    }

    fun all(): List<String> = history.toList()
}
