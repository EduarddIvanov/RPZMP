package ua.kpi.tv33.gas.data

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import java.io.OutputStream

data class ReportRow(
    val type: SensorType,
    val last: Float?,
    val stats: Stats?,
    val limit: Float,
    val history: List<Float>
) {
    val status: String
        get() = when {
            last == null -> "Немає даних"
            last > limit -> "Перевищення"
            else -> "Норма"
        }
}

data class ReportData(
    val generatedAt: String,
    val rows: List<ReportRow>,
    val alerts: List<AlertEntry>,
    val attachments: Map<PlantObject, Int>,
    val samplesCount: Int
)

object ReportBuilder {
    private const val W = 595
    private const val H = 842
    private const val M = 40f

    private val text = Paint().apply { color = Color.BLACK; textSize = 9f; isAntiAlias = true }
    private val bold = Paint(text).apply { typeface = Typeface.DEFAULT_BOLD }
    private val title = Paint(bold).apply { textSize = 18f }
    private val h2 = Paint(bold).apply { textSize = 12f }
    private val line = Paint().apply { color = Color.LTGRAY; strokeWidth = 0.5f }

    fun write(data: ReportData, out: OutputStream) {
        val doc = PdfDocument()
        val pager = Pager(doc)
        pager.newPage()
        pager.canvas.drawText("Звіт про стан ТЕС на природному газі", M, pager.y + 14, title)
        pager.y += 28
        pager.canvas.drawText("Сформовано: ${data.generatedAt}", M, pager.y + 9, text)
        pager.y += 14
        pager.canvas.drawText("Записів у журналі вимірювань: ${data.samplesCount}", M, pager.y + 9, text)
        pager.y += 26

        sensorTable(pager, data)
        charts(pager, data)
        alerts(pager, data)
        attachments(pager, data)

        pager.finish()
        doc.writeTo(out)
        doc.close()
    }

    private fun sensorTable(p: Pager, data: ReportData) {
        p.canvas.drawText("1. Показники датчиків", M, p.y + 12, h2)
        p.y += 22
        val cols = floatArrayOf(M, 225f, 285f, 335f, 385f, 435f, 490f)
        val head = listOf("Датчик", "Зараз", "Мін", "Серед.", "Макс", "Поріг", "Стан")
        head.forEachIndexed { i, s -> p.canvas.drawText(s, cols[i], p.y + 9, bold) }
        p.y += 14
        p.canvas.drawLine(M, p.y, W - M, p.y, line)
        data.rows.forEach { r ->
            p.ensure(16f)
            val st = r.stats
            val cells = listOf(
                r.type.title,
                r.last?.let { "%.1f".format(it) } ?: "-",
                st?.let { "%.1f".format(it.min) } ?: "-",
                st?.let { "%.1f".format(it.avg) } ?: "-",
                st?.let { "%.1f".format(it.max) } ?: "-",
                "%.1f".format(r.limit),
                r.status
            )
            cells.forEachIndexed { i, s ->
                val paint = if (i == 6 && r.status == "Перевищення") Paint(bold).apply { color = Color.RED } else text
                p.canvas.drawText(s, cols[i], p.y + 11, paint)
            }
            p.y += 16
            p.canvas.drawLine(M, p.y, W - M, p.y, line)
        }
        p.y += 18
    }

    private fun charts(p: Pager, data: ReportData) {
        p.ensure(30f)
        p.canvas.drawText("2. Динаміка показників", M, p.y + 12, h2)
        p.y += 22
        val w = (W - 2 * M - 20f) / 2
        val h = 85f
        data.rows.chunked(2).forEach { pair ->
            p.ensure(h + 24f)
            pair.forEachIndexed { i, row ->
                chart(p.canvas, row, M + i * (w + 20f), p.y, w, h)
            }
            p.y += h + 24f
        }
    }

    private fun chart(c: Canvas, row: ReportRow, x: Float, y: Float, w: Float, h: Float) {
        c.drawText("${row.type.title}, ${row.type.unit}", x, y + 9, bold)
        val top = y + 14
        val box = Paint().apply { style = Paint.Style.STROKE; color = Color.GRAY; strokeWidth = 0.7f }
        c.drawRect(x, top, x + w, top + h - 14, box)
        val height = h - 14
        fun yOf(v: Float) = top + height - (v - row.type.min) / (row.type.max - row.type.min) * height
        val limitPaint = Paint().apply { color = Color.RED; strokeWidth = 0.8f }
        val ly = yOf(row.limit).coerceIn(top, top + height)
        c.drawLine(x, ly, x + w, ly, limitPaint)
        if (row.history.size < 2) return
        val linePaint = Paint().apply {
            color = Color.parseColor("#1565C0"); strokeWidth = 1.2f; isAntiAlias = true
        }
        val step = w / (row.history.size - 1)
        for (i in 1 until row.history.size) {
            c.drawLine(
                x + (i - 1) * step, yOf(row.history[i - 1]).coerceIn(top, top + height),
                x + i * step, yOf(row.history[i]).coerceIn(top, top + height), linePaint
            )
        }
    }

    private fun alerts(p: Pager, data: ReportData) {
        p.ensure(40f)
        p.canvas.drawText("3. Журнал перевищень", M, p.y + 12, h2)
        p.y += 22
        if (data.alerts.isEmpty()) {
            p.canvas.drawText("Перевищень за період не зафіксовано", M, p.y + 9, text)
            p.y += 20
            return
        }
        data.alerts.forEach { a ->
            p.ensure(14f)
            p.canvas.drawText(a.time, M, p.y + 9, text)
            p.canvas.drawText(a.type.title, M + 70, p.y + 9, text)
            p.canvas.drawText("%.1f %s (поріг %.1f)".format(a.value, a.type.unit, a.limit), M + 290, p.y + 9, text)
            p.y += 14
        }
        p.y += 14
    }

    private fun attachments(p: Pager, data: ReportData) {
        p.ensure(40f)
        p.canvas.drawText("4. Фото і документи за об'єктами", M, p.y + 12, h2)
        p.y += 22
        PlantObject.values().forEach { o ->
            p.ensure(14f)
            p.canvas.drawText("${o.title}: ${data.attachments[o] ?: 0}", M, p.y + 9, text)
            p.y += 14
        }
    }

    // допомагає розбивати вміст на сторінки
    private class Pager(private val doc: PdfDocument) {
        private var page: PdfDocument.Page? = null
        private var number = 0
        var y = M
        val canvas: Canvas get() = page!!.canvas

        fun newPage() {
            finish()
            number++
            page = doc.startPage(PdfDocument.PageInfo.Builder(W, H, number).create())
            y = M
        }

        fun ensure(height: Float) {
            if (y + height > H - M) newPage()
        }

        fun finish() {
            page?.let {
                // номер сторінки внизу
                it.canvas.drawText("Стор. $number", W / 2f - 15, H - 20f, Paint().apply { textSize = 8f; color = Color.GRAY })
                doc.finishPage(it)
            }
            page = null
        }
    }
}
