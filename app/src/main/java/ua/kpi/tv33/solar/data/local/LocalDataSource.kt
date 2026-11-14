package ua.kpi.tv33.solar.data.local

import ua.kpi.tv33.solar.data.model.SolarForecast
import ua.kpi.tv33.solar.data.model.SolarStation

// Локальний кеш у памʼяті.
class LocalDataSource {
    private var stations: List<SolarStation> = emptyList()
    private val forecasts = mutableMapOf<Int, List<SolarForecast>>()

    fun saveStations(list: List<SolarStation>) { stations = list }
    fun stations(): List<SolarStation> = stations
    fun saveForecasts(id: Int, list: List<SolarForecast>) { forecasts[id] = list }
    fun forecasts(id: Int): List<SolarForecast> = forecasts[id].orEmpty()
    fun hasStations(): Boolean = stations.isNotEmpty()
}
