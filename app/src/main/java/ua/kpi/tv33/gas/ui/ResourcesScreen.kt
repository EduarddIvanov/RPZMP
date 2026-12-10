package ua.kpi.tv33.gas.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ResourcesScreen(vm: MonitorViewModel, s: MonitorState) {
    val r = s.resources
    val accent = Color(0xFF1565C0)

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionTitle("Ресурси пристрою") }
        if (r == null) {
            item { Text("Очікування перших даних...") }
        } else {
            item {
                ResourceCard(
                    title = "Процесор (застосунок)",
                    value = "%.1f %%".format(r.cpu),
                    history = s.cpuHistory,
                    max = 100f,
                    color = Color(0xFFE65100)
                )
            }
            item {
                ResourceCard(
                    title = "Пам'ять застосунку (heap)",
                    value = "%.0f з %.0f МБ".format(r.heapUsedMb, r.heapMaxMb),
                    history = s.heapHistory,
                    max = r.heapMaxMb,
                    color = Color(0xFF6A1B9A),
                    extra = "Вільна пам'ять системи: %.0f з %.0f МБ".format(r.sysAvailMb, r.sysTotalMb)
                )
            }
            item {
                ResourceCard(
                    title = "Мережа: ${r.network}",
                    value = "↓ %.1f КБ/с, ↑ %.1f КБ/с".format(r.rxKbs, r.txKbs),
                    history = s.rxHistory,
                    max = (s.rxHistory.maxOrNull() ?: 1f).coerceAtLeast(10f),
                    color = Color(0xFF2E7D32)
                )
            }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        val ratio = if (r.battery < 0) 0f else r.battery / 100f
                        GaugeView(
                            ratio = ratio,
                            valueText = if (r.battery < 0) "-" else "${r.battery}%",
                            color = accent,
                            alarm = r.battery in 0..19 && !r.charging,
                            scale = 0.9f
                        )
                        Column {
                            Text("Батарея", style = MaterialTheme.typography.titleMedium)
                            Text(if (r.charging) "Заряджається" else "Живлення від батареї")
                            Text("Температура: %.1f °C".format(r.batteryTemp))
                        }
                    }
                }
            }
        }

        item { SectionTitle("Налаштування в реальному часі") }
        item {
            Column {
                Text("Період оновлення ресурсів: ${s.resourcePeriod / 1000.0} с")
                Slider(
                    value = s.resourcePeriod.toFloat(),
                    onValueChange = { vm.setResourcePeriod((it / 500).toInt().coerceAtLeast(1) * 500L) },
                    valueRange = 500f..5000f
                )
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Економний режим", modifier = Modifier.weight(1f))
                Switch(checked = s.manualSave, onCheckedChange = vm::setManualSave)
            }
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Вмикати автоматично при заряді нижче 20%", modifier = Modifier.weight(1f))
                Switch(checked = s.autoSave, onCheckedChange = vm::setAutoSave)
            }
        }
        item {
            Text(
                if (s.powerSave) "Економний режим увімкнено: анімації вимкнено, датчики оновлюються раз на секунду"
                else "Економний режим вимкнено",
                color = MaterialTheme.colorScheme.primary
            )
        }
        item { Text("", modifier = Modifier.padding(16.dp)) }
    }
}

@Composable
private fun ResourceCard(
    title: String,
    value: String,
    history: List<Float>,
    max: Float,
    color: Color,
    extra: String? = null
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(value)
            extra?.let { Text(it, style = MaterialTheme.typography.labelSmall) }
            LineChart(history, 0f, max, max, color)
        }
    }
}
