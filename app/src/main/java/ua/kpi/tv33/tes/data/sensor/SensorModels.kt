package ua.kpi.tv33.tes.data.sensor

// Датчики ТЕС: перші чотири імітуються, останні два беруться з сенсорів телефону
enum class SensorType(
    val title: String,
    val unit: String,
    val min: Float,
    val max: Float,
    val defaultLimit: Float,
    val color: Long
) {
    TURBINE_TEMP("Температура газової турбіни", "°C", 300f, 700f, 600f, 0xFFE65100),
    GAS_PRESSURE("Тиск газу на вході", "бар", 10f, 50f, 42f, 0xFF1565C0),
    CURRENT("Струм генератора", "А", 0f, 2000f, 1700f, 0xFF6A1B9A),
    VOLTAGE("Напруга генератора", "кВ", 9f, 12f, 11.4f, 0xFF2E7D32),
    VIBRATION("Вібрація корпусу", "м/с²", 0f, 20f, 8f, 0xFFC62828),
    ROTATION("Обертання вала", "рад/с", 0f, 10f, 6f, 0xFF00838F)
}

data class Reading(
    val type: SensorType,
    val value: Float,
    val x: Float = 0f,
    val y: Float = 0f
)

enum class SortMode(val label: String) {
    NAME("За назвою"),
    VALUE("За значенням"),
    LOAD("За навантаженням")
}

interface AlarmNotifier {
    fun notify(type: SensorType, value: Float, limit: Float)
}
