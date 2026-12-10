package ua.kpi.tv33.gas.ui

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.snap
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
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import ua.kpi.tv33.gas.data.SensorType
import kotlin.math.hypot

// в економному режимі анімації вимикаються
val LocalAnimations = compositionLocalOf { true }

@Composable
private fun spec(ms: Int): FiniteAnimationSpec<Float> = if (LocalAnimations.current) tween(ms) else snap()

// Індикатор аварії, що пульсує
@Composable
fun PulseDot(color: Color, modifier: Modifier = Modifier) {
    val on = LocalAnimations.current
    val a = if (on) {
        val t = rememberInfiniteTransition(label = "pulse")
        val v by t.animateFloat(
            0.25f, 1f,
            infiniteRepeatable(tween(600), RepeatMode.Reverse),
            label = "pulseAlpha"
        )
        v
    } else 1f
    Canvas(modifier = modifier.size(14.dp).alpha(a)) { drawCircle(color) }
}

// Користувацький компонент: круговий індикатор значення датчика
@Composable
fun GaugeView(
    ratio: Float,
    valueText: String,
    color: Color,
    alarm: Boolean,
    scale: Float,
    modifier: Modifier = Modifier
) {
    val animated by animateFloatAsState(ratio, spec(500), label = "gauge")
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val arcColor = if (alarm) Color(0xFFD32F2F) else color

    Box(modifier = modifier.size((120 * scale).dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size((120 * scale).dp)) {
            val stroke = Stroke(width = size.minDimension * 0.12f, cap = StrokeCap.Round)
            val pad = stroke.width / 2
            val arcSize = Size(size.width - stroke.width, size.height - stroke.width)
            drawArc(trackColor, 135f, 270f, false, Offset(pad, pad), arcSize, style = stroke)
            drawArc(arcColor, 135f, 270f * animated, false, Offset(pad, pad), arcSize, style = stroke)
        }
        Text(valueText, style = MaterialTheme.typography.titleSmall, color = arcColor)
    }
}

// Графік зміни значення в часі з лінією порогу
@Composable
fun LineChart(
    values: List<Float>,
    min: Float,
    max: Float,
    limit: Float,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.fillMaxWidth().height(90.dp)) {
        fun yOf(v: Float) = size.height - (v - min) / (max - min) * size.height

        drawLine(Color(0xFFD32F2F), Offset(0f, yOf(limit)), Offset(size.width, yOf(limit)), strokeWidth = 2f)
        if (values.size < 2) return@Canvas

        val step = size.width / (values.size - 1)
        val path = Path()
        values.forEachIndexed { i, v ->
            val p = Offset(i * step, yOf(v.coerceIn(min, max)))
            if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
        }
        drawPath(path, color, style = Stroke(width = 4f, cap = StrokeCap.Round))
    }
}

// Діаграма завантаженості датчиків (частка від діапазону)
@Composable
fun BarChart(items: List<Triple<String, Float, Color>>, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxWidth()) {
        items.forEach { (label, ratio, color) ->
            val animated by animateFloatAsState(ratio, spec(400), label = "bar")
            Text(label, style = MaterialTheme.typography.labelSmall)
            Canvas(modifier = Modifier.fillMaxWidth().height(14.dp)) {
                drawRect(Color(0x22000000), size = size)
                drawRect(color, size = Size(size.width * animated, size.height))
            }
        }
    }
}

// Компас-вектор: напрямок і величина прискорення в площині XY
@Composable
fun VectorCompass(x: Float, y: Float, color: Color, scale: Float, modifier: Modifier = Modifier) {
    val ax by animateFloatAsState(x, spec(200), label = "vx")
    val ay by animateFloatAsState(y, spec(200), label = "vy")
    val ring = MaterialTheme.colorScheme.outline

    Canvas(modifier = modifier.size((140 * scale).dp)) {
        val c = center
        val r = size.minDimension / 2
        drawCircle(ring, r, c, style = Stroke(2f))
        drawCircle(ring, r / 2, c, style = Stroke(1f))
        drawLine(ring, Offset(c.x - r, c.y), Offset(c.x + r, c.y), 1f)
        drawLine(ring, Offset(c.x, c.y - r), Offset(c.x, c.y + r), 1f)

        // 10 м/с² відповідає краю кола
        val k = r / 10f
        val len = hypot(ax, ay).coerceAtLeast(0.001f)
        val cut = if (len * k > r) r / (len * k) else 1f
        val tip = Offset(c.x + ax * k * cut, c.y - ay * k * cut)
        drawLine(color, c, tip, strokeWidth = 6f, cap = StrokeCap.Round)
        drawCircle(color, 8f, tip)
    }
}

fun SensorType.composeColor() = Color(color)

