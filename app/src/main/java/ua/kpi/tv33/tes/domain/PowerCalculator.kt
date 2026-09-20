package ua.kpi.tv33.tes.domain

// Розрахунок електричної потужності ТЕЦ на природному газі
class PowerCalculator {

    // потужність у МВт: витрата газу * теплотворність * ККД
    fun electricPower(gasFlow: Double, heatValue: Double, efficiency: Double): Double {
        val flowPerSecond = gasFlow * 1000.0 / 3600.0
        val thermalPower = flowPerSecond * heatValue
        return thermalPower * (efficiency / 100.0)
    }

    fun fuelConsumptionPerHour(gasFlow: Double): Double = gasFlow * 1000.0

    fun parse(value: String): Double? = value.replace(',', '.').toDoubleOrNull()
}
