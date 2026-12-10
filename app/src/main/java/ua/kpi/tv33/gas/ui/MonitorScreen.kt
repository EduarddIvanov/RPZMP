@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package ua.kpi.tv33.gas.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ua.kpi.tv33.gas.data.SensorType
import ua.kpi.tv33.gas.data.SortMode

private val accents = listOf(Color(0xFFE65100), Color(0xFF1565C0), Color(0xFF2E7D32), Color(0xFF6A1B9A))

@Composable
fun MonitorScreen(vm: MonitorViewModel, s: MonitorState) {
    val visible = s.visible()

    run {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { SectionTitle("Датчики для відображення") }
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SensorType.values().forEach { t ->
                        FilterChip(
                            selected = t in s.selected,
                            onClick = { vm.toggle(t) },
                            label = { Text(t.title) }
                        )
                    }
                }
            }

            item { SectionTitle("Сортування і фільтр") }
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SortMode.values().forEach { m ->
                        FilterChip(selected = s.sort == m, onClick = { vm.setSort(m) }, label = { Text(m.label) })
                    }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Лише з перевищенням порогу", modifier = Modifier.weight(1f))
                    Switch(checked = s.onlyAlarm, onCheckedChange = vm::setOnlyAlarm)
                }
            }
            item {
                Text("Діапазон навантаження: ${(s.range.start * 100).toInt()}% - ${(s.range.endInclusive * 100).toInt()}%")
                RangeSlider(value = s.range, onValueChange = vm::setRange)
            }

            item { SectionTitle("Налаштування відображення") }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Button(onClick = vm::nextAccent) { Text("Змінити колір") }
                    Slider(
                        value = s.gaugeScale,
                        onValueChange = vm::setScale,
                        valueRange = 0.7f..1.4f,
                        modifier = Modifier.padding(start = 12.dp)
                    )
                }
            }

            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        VectorCompass(s.vector.first, s.vector.second, accents[s.accentIndex], s.gaugeScale)
                        Column {
                            Text("Вектор вібрації", style = MaterialTheme.typography.titleMedium)
                            Text("X: %.2f".format(s.vector.first))
                            Text("Y: %.2f".format(s.vector.second))
                        }
                    }
                }
            }

            item { SectionTitle("Показники (${visible.size})") }
            if (visible.isEmpty()) {
                item { Text("Немає датчиків за обраними умовами") }
            }
            items(visible, key = { it.name }) { t ->
                SensorCard(
                    type = t,
                    value = s.latest[t],
                    history = s.history[t].orEmpty(),
                    ratio = s.ratio(t),
                    limit = s.limits[t] ?: t.defaultLimit,
                    alarm = s.isAlarm(t),
                    scale = s.gaugeScale,
                    accent = accents[s.accentIndex],
                    onLimit = { vm.setLimit(t, it) }
                )
            }

            item { SectionTitle("Завантаженість датчиків") }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    BarChart(
                        items = visible.map { Triple(it.title, s.ratio(it), it.composeColor()) },
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SectionTitle("Журнал перевищень", Modifier.weight(1f))
                    TextButton(onClick = vm::clearAlerts) { Text("Очистити") }
                }
            }
            if (s.alerts.isEmpty()) {
                item { Text("Перевищень поки немає") }
            }
            items(s.alerts) { a ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(a.time, modifier = Modifier.weight(1.2f))
                    Text(a.type.title, modifier = Modifier.weight(3f))
                    Text("%.1f / %.1f".format(a.value, a.limit), modifier = Modifier.weight(1.8f))
                }
            }
            item { Text("", modifier = Modifier.padding(16.dp)) }
        }
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, modifier = modifier)
}

@Composable
private fun SensorCard(
    type: SensorType,
    value: Float?,
    history: List<Float>,
    ratio: Float,
    limit: Float,
    alarm: Boolean,
    scale: Float,
    accent: Color,
    onLimit: (Float) -> Unit
) {
    val container by animateColorAsState(
        if (alarm) Color(0x33D32F2F) else MaterialTheme.colorScheme.surfaceVariant,
        label = "cardColor"
    )
    Card(
        modifier = Modifier.fillMaxWidth().animateContentSize(),
        colors = CardDefaults.cardColors(containerColor = container)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(type.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                AnimatedVisibility(visible = alarm) { PulseDot(Color(0xFFD32F2F)) }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GaugeView(
                    ratio = ratio,
                    valueText = if (value == null) "-" else "%.1f %s".format(value, type.unit),
                    color = accent,
                    alarm = alarm,
                    scale = scale
                )
                Column {
                    Text(if (alarm) "Перевищення порогу" else "Норма", color = if (alarm) Color(0xFFD32F2F) else Color(0xFF2E7D32))
                    Text("Поріг: %.1f %s".format(limit, type.unit))
                }
            }
            LineChart(history, type.min, type.max, limit, type.composeColor())
            Slider(value = limit, onValueChange = onLimit, valueRange = type.min..type.max)
        }
    }
}
