package ua.kpi.tv33.solar.data.remote

import android.util.Log

object ErrorLogger {
    private const val TAG = "SolarError"
    private val history = mutableListOf<String>()
    fun log(message: String) { history.add(message); Log.e(TAG, message) }
    fun all(): List<String> = history.toList()
}
