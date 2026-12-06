package ua.kpi.tv33.tes.domain

// Розрахунки для газового енергоблоку
object PowerCalculator {
    // густина природного газу, кг/м³, і вихід CO2 на 1 кг метану
    private const val GAS_DENSITY = 0.72
    private const val CO2_PER_KG_GAS = 2.75

    // теплова потужність палива, МВт: витрата (м³/год) * теплота згоряння (МДж/м³) / 3600
    fun fuelPowerMw(gasFlow: Double, heatValue: Double): Double = gasFlow * heatValue / 3600.0

    // електрична потужність з урахуванням ККД, МВт
    fun electricPowerMw(gasFlow: Double, heatValue: Double, efficiency: Double): Double =
        fuelPowerMw(gasFlow, heatValue) * efficiency / 100.0

    // викиди CO2, т/год
    fun co2TonsPerHour(gasFlow: Double): Double = gasFlow * GAS_DENSITY * CO2_PER_KG_GAS / 1000.0

    // питома витрата газу на 1 МВт·год виробленої електроенергії, м³
    fun specificGasConsumption(gasFlow: Double, powerMw: Double): Double =
        if (powerMw > 0) gasFlow / powerMw else 0.0
}
