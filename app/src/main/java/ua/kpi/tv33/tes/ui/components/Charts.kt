package ua.kpi.tv33.tes.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import ua.kpi.tv33.tes.ui.theme.AlarmRed
import kotlin.math.hypot

// Круговий індикатор значення датчика (дуга 270°)
@Composable
fun GaugeView(
    ratio: Float,
    valueText: String,
    color: Color,
    alarm: Boolean,
    scale: Float = 1f,
    modifier: Modifier = Modifier
) {
    val animated by animateFloatAsState(ratio, tween(500), label = "gauge")
    val track = MaterialTheme.colorScheme.surfaceVariant
    val arcColor = if (alarm) AlarmRed else color
    val side = (110 * scale).dp

    Box(modifier = modifier.size(side), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(side)) {
            val stroke = Stroke(width = size.minDimension * 0.12f, cap = StrokeCap.Round)
            val pad = stroke.width / 2
            val arcSize = Size(size.width - stroke.width, size.height - stroke.width)
            drawArc(track, 135f, 270f, false, Offset(pad, pad), arcSize, style = stroke)
            drawArc(arcColor, 135f, 270f * animated, false, Offset(pad, pad), arcSize, style = stroke)
        }
        Text(valueText, style = MaterialTheme.typography.labelLarge, color = arcColor)
    }
}

// Лінійний графік з горизонтальною лінією порогу
@Composable
fun LineChart(
    values: List<Float>,
    min: Float,
    max: Float,
    color: Color,
    modifier: Modifier = Modifier,
    limit: Float? = null
) {
    val grid = MaterialTheme.colorScheme.outlineVariant
    Canvas(modifier = modifier.fillMaxWidth().height(90.dp)) {
        fun yOf(v: Float) = size.height - (v.coerceIn(min, max) - min) / (max - min) * size.height

        for (i in 0..4) {
            val y = size.height * i / 4
            drawLine(grid, Offset(0f, y), Offset(size.width, y), 1f)
        }
        if (limit != null) {
            drawLine(AlarmRed, Offset(0f, yOf(limit)), Offset(size.width, yOf(limit)), strokeWidth = 2f)
        }
        if (values.size < 2) return@Canvas

        val step = size.width / (values.size - 1)
        val path = Path()
        values.forEachIndexed { i, v ->
            if (i == 0) path.moveTo(0f, yOf(v)) else path.lineTo(i * step, yOf(v))
        }
        drawPath(path, color, style = Stroke(width = 4f, cap = StrokeCap.Round))
    }
}

// Горизонтальна стовпчикова діаграма, ratio від 0 до 1
@Composable
fun BarChart(items: List<Triple<String, Float, Color>>, modifier: Modifier = Modifier) {
    val track = MaterialTheme.colorScheme.surfaceVariant
    Column(modifier = modifier.fillMaxWidth()) {
        items.forEach { (label, ratio, color) ->
            val animated by animateFloatAsState(ratio.coerceIn(0f, 1f), tween(400), label = "bar")
            Text(label, style = MaterialTheme.typography.labelMedium)
            Canvas(modifier = Modifier.fillMaxWidth().height(14.dp)) {
                drawRect(track, size = size)
                drawRect(color, size = Size(size.width * animated, size.height))
            }
        }
    }
}

// Вектор прискорення в площині XY за даними акселерометра
@Composable
fun VectorCompass(x: Float, y: Float, color: Color, scale: Float = 1f, modifier: Modifier = Modifier) {
    val ax by animateFloatAsState(x, tween(200), label = "vx")
    val ay by animateFloatAsState(y, tween(200), label = "vy")
    val ring = MaterialTheme.colorScheme.outline

    Canvas(modifier = modifier.size((130 * scale).dp)) {
        val c = center
        val r = size.minDimension / 2
        drawCircle(ring, r, c, style = Stroke(2f))
        drawCircle(ring, r / 2, c, style = Stroke(1f))
        drawLine(ring, Offset(c.x - r, c.y), Offset(c.x + r, c.y), 1f)
        drawLine(ring, Offset(c.x, c.y - r), Offset(c.x, c.y + r), 1f)

        // край кола відповідає 10 м/с², довший вектор обрізається
        val k = r / 10f
        val len = hypot(ax, ay).coerceAtLeast(0.001f)
        val cut = if (len * k > r) r / (len * k) else 1f
        val tip = Offset(c.x + ax * k * cut, c.y - ay * k * cut)
        drawLine(color, c, tip, strokeWidth = 6f, cap = StrokeCap.Round)
        drawCircle(color, 8f, tip)
    }
}
