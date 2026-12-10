package ua.kpi.tv33.gas.data

// Один записаний показник датчика
data class Sample(val time: Long, val type: SensorType, val value: Float)

data class Stats(val count: Int, val min: Float, val max: Float, val avg: Float)

fun statsOf(values: List<Float>): Stats? {
    if (values.isEmpty()) return null
    return Stats(values.size, values.min(), values.max(), values.average().toFloat())
}

fun List<Sample>.statsByType(): Map<SensorType, Stats> =
    groupBy { it.type }
        .mapNotNull { (type, list) -> statsOf(list.map { it.value })?.let { type to it } }
        .toMap()
