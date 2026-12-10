package ua.kpi.tv33.gas.data

import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.util.Locale

enum class DataFormat(val mime: String, val ext: String) {
    CSV("text/csv", "csv"),
    JSON("application/json", "json")
}

// skipped - кількість рядків, які не вдалося розібрати
data class ImportResult(
    val samples: List<Sample>,
    val skipped: Int = 0,
    val error: String? = null
)

object DataExchange {
    const val CSV_HEADER = "time_ms;sensor;value;unit"

    fun toCsv(samples: List<Sample>): String {
        val sb = StringBuilder(CSV_HEADER).append('\n')
        samples.forEach {
            sb.append(it.time).append(';')
                .append(it.type.name).append(';')
                .append(String.format(Locale.US, "%.2f", it.value)).append(';')
                .append(it.type.unit).append('\n')
        }
        return sb.toString()
    }

    fun parseCsv(text: String): ImportResult {
        val samples = mutableListOf<Sample>()
        var skipped = 0
        text.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.forEachIndexed { i, line ->
            if (i == 0 && line.startsWith("time", ignoreCase = true)) return@forEachIndexed
            val parts = line.split(';')
            val time = parts.getOrNull(0)?.trim()?.toLongOrNull()
            val type = SensorType.values().firstOrNull { it.name == parts.getOrNull(1)?.trim() }
            val value = parts.getOrNull(2)?.trim()?.replace(',', '.')?.toFloatOrNull()
            if (time == null || type == null || value == null) skipped++
            else samples += Sample(time, type, value)
        }
        return ImportResult(samples, skipped)
    }

    fun toJson(samples: List<Sample>, exportedAt: Long): String {
        val arr = JSONArray()
        samples.forEach {
            arr.put(
                JSONObject()
                    .put("time", it.time)
                    .put("sensor", it.type.name)
                    .put("value", Math.round(it.value * 100) / 100.0)
                    .put("unit", it.type.unit)
            )
        }
        return JSONObject()
            .put("plant", "TPP-GAS")
            .put("exportedAt", exportedAt)
            .put("samples", arr)
            .toString(2)
    }

    // приймає і об'єкт з полем samples, і просто масив записів
    fun parseJson(text: String): ImportResult {
        return try {
            val trimmed = text.trim()
            val arr = if (trimmed.startsWith("[")) JSONArray(trimmed)
            else JSONObject(trimmed).getJSONArray("samples")
            val samples = mutableListOf<Sample>()
            var skipped = 0
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i)
                val type = SensorType.values().firstOrNull { it.name == o?.optString("sensor") }
                if (o == null || type == null || !o.has("time") || !o.has("value")) {
                    skipped++
                    continue
                }
                samples += Sample(o.getLong("time"), type, o.getDouble("value").toFloat())
            }
            ImportResult(samples, skipped)
        } catch (e: JSONException) {
            ImportResult(emptyList(), error = "Некоректний JSON: ${e.message}")
        }
    }

    // формат визначається за першим символом вмісту
    fun parse(text: String): ImportResult {
        val first = text.trimStart().firstOrNull()
        return if (first == '{' || first == '[') parseJson(text) else parseCsv(text)
    }
}
