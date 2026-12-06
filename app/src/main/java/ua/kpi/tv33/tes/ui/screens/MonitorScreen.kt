@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package ua.kpi.tv33.tes.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ua.kpi.tv33.tes.data.sensor.SensorType
import ua.kpi.tv33.tes.data.sensor.SortMode
import ua.kpi.tv33.tes.ui.components.BarChart
import ua.kpi.tv33.tes.ui.components.EmptyText
import ua.kpi.tv33.tes.ui.components.GaugeView
import ua.kpi.tv33.tes.ui.components.LineChart
import ua.kpi.tv33.tes.ui.components.SectionTitle
import ua.kpi.tv33.tes.ui.components.VectorCompass
import ua.kpi.tv33.tes.ui.theme.AlarmRed
import ua.kpi.tv33.tes.ui.theme.NormalGreen
import ua.kpi.tv33.tes.ui.viewmodel.MonitorViewModel

private val accents = listOf(Color(0xFFE65100), Color(0xFF1565C0), Color(0xFF2E7D32), Color(0xFF6A1B9A))

@Composable
fun MonitorScreen(vm: MonitorViewModel) {
    val s by vm.state.collectAsState()
    val visible = s.visible()
    val accent = accents[s.accentIndex]
    var showSettings by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            val alarms = SensorType.values().count { s.isAlarm(it) }
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Стан станції", style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (alarms == 0) "Усі параметри в нормі" else "Перевищень порогу: $alarms",
                            color = if (alarms == 0) NormalGreen else AlarmRed
                        )
                    }
                    OutlinedButton(onClick = { showSettings = !showSettings }) {
                        Text(if (showSettings) "Сховати" else "Налаштування")
                    }
                }
            }
        }

        if (showSettings) {
            item { SectionTitle("Датчики для відображення") }
            item {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SensorType.values().forEach { t ->
                        FilterChip(selected = t in s.selected, onClick = { vm.toggle(t) }, label = { Text(t.title) })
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
                Text("Навантаження: ${(s.range.start * 100).toInt()}% - ${(s.range.endInclusive * 100).toInt()}%")
                RangeSlider(value = s.range, onValueChange = vm::setRange)
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedButton(onClick = vm::nextAccent) { Text("Колір") }
                    Text("Масштаб", modifier = Modifier.padding(horizontal = 8.dp))
                    Slider(value = s.gaugeScale, onValueChange = vm::setScale, valueRange = 0.7f..1.4f)
                }
            }
        }

        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    VectorCompass(s.vector.first, s.vector.second, accent, s.gaugeScale)
                    Column {
                        Text("Вектор вібрації", style = MaterialTheme.typography.titleMedium)
                        Text("X: %.2f м/с²".format(s.vector.first))
                        Text("Y: %.2f м/с²".format(s.vector.second))
                    }
                }
            }
        }

        item { SectionTitle("Показники датчиків (${visible.size})") }
        if (visible.isEmpty()) item { EmptyText("Немає датчиків за обраними умовами") }

        items(visible, key = { it.name }) { t ->
            SensorCard(
                type = t,
                value = s.latest[t],
                history = s.history[t].orEmpty(),
                ratio = s.ratio(t),
                limit = s.limits[t] ?: t.defaultLimit,
                alarm = s.isAlarm(t),
                scale = s.gaugeScale,
                accent = accent,
                onLimit = { vm.setLimit(t, it) }
            )
        }

        if (visible.isNotEmpty()) {
            item { SectionTitle("Навантаження датчиків") }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    BarChart(
                        items = visible.map { Triple(it.title, s.ratio(it), if (s.isAlarm(it)) AlarmRed else Color(it.color)) },
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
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
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(type.title, style = MaterialTheme.typography.titleMedium)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                GaugeView(
                    ratio = ratio,
                    valueText = if (value == null) "-" else "%.1f %s".format(value, type.unit),
                    color = accent,
                    alarm = alarm,
                    scale = scale
                )
                Column {
                    Text(if (alarm) "Перевищення порогу" else "Норма", color = if (alarm) AlarmRed else NormalGreen)
                    Text("Поріг: %.1f %s".format(limit, type.unit))
                    Text("Діапазон: %.0f - %.0f".format(type.min, type.max), style = MaterialTheme.typography.bodySmall)
                }
            }
            LineChart(history, type.min, type.max, Color(type.color), limit = limit)
            Slider(value = limit, onValueChange = onLimit, valueRange = type.min..type.max)
        }
    }
}
