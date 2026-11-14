package ua.kpi.tv33.solar.data.local

import ua.kpi.tv33.solar.data.model.SolarForecast
import ua.kpi.tv33.solar.data.model.SolarStation

// Локальне джерело даних - кеш у памʼяті. Repository бере дані звідси,
// коли мережа недоступна, і оновлює його після вдалих мережевих запитів.
class LocalDataSource {
    private var stations: List<SolarStation> = emptyList()
    private val forecasts = mutableMapOf<Int, List<SolarForecast>>()

    fun saveStations(list: List<SolarStation>) { stations = list }
    fun stations(): List<SolarStation> = stations

    fun saveForecasts(stationId: Int, list: List<SolarForecast>) { forecasts[stationId] = list }
    fun forecasts(stationId: Int): List<SolarForecast> = forecasts[stationId].orEmpty()

    fun hasStations(): Boolean = stations.isNotEmpty()
}
