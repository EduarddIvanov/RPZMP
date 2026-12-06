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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ua.kpi.tv33.tes.data.remote.model.PowerUnit
import ua.kpi.tv33.tes.data.remote.model.UnitStatus
import ua.kpi.tv33.tes.ui.components.BarChart
import ua.kpi.tv33.tes.ui.components.EmptyText
import ua.kpi.tv33.tes.ui.components.ErrorCard
import ua.kpi.tv33.tes.ui.components.SectionTitle
import ua.kpi.tv33.tes.ui.components.StatCard
import ua.kpi.tv33.tes.ui.viewmodel.UnitSort
import ua.kpi.tv33.tes.ui.viewmodel.UnitsViewModel

private fun statusColor(s: UnitStatus) = when (s) {
    UnitStatus.RUNNING -> Color(0xFF2E7D32)
    UnitStatus.RESERVE -> Color(0xFF1565C0)
    UnitStatus.REPAIR -> Color(0xFFD32F2F)
}

@Composable
fun UnitsScreen(vm: UnitsViewModel) {
    val state by vm.state.collectAsState()
    val visible by vm.visible.collectAsState()
    val query by vm.query.collectAsState()
    val sort by vm.sort.collectAsState()
    val status by vm.status.collectAsState()
    val totals by vm.totals.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatCard("Навантаження, МВт", "%.1f".format(totals.first), Modifier.weight(1f))
                StatCard("Встановлена, МВт", "%.0f".format(totals.second), Modifier.weight(1f))
            }
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { vm.query.value = it },
                label = { Text("Пошук за назвою або типом") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = vm::refresh) { Icon(Icons.Default.Refresh, contentDescription = "Оновити") }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(selected = status == null, onClick = { vm.status.value = null }, label = { Text("Усі") })
                UnitStatus.values().forEach { st ->
                    FilterChip(selected = status == st, onClick = { vm.status.value = st }, label = { Text(st.title) })
                }
            }
        }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Сортування:", modifier = Modifier.align(Alignment.CenterVertically))
                UnitSort.values().forEach { srt ->
                    FilterChip(selected = sort == srt, onClick = { vm.sort.value = srt }, label = { Text(srt.label) })
                }
            }
        }

        if (state.loading) item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
        state.error?.let { msg -> item { ErrorCard(msg, onRetry = vm::refresh) } }

        if (!state.loading && visible.isEmpty()) item { EmptyText("Енергоблоків не знайдено") }
        items(visible, key = { it.id }) { UnitCard(it) }

        if (visible.isNotEmpty()) {
            item { SectionTitle("Завантаження блоків") }
            item {
                Card(modifier = Modifier.fillMaxWidth()) {
                    BarChart(
                        items = visible.map { Triple("${it.name}: %.0f%%".format(it.loadPercent), (it.loadPercent / 100).toFloat(), statusColor(it.status)) },
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun UnitCard(u: PowerUnit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(u.name, style = MaterialTheme.typography.titleMedium)
                Text(u.type, style = MaterialTheme.typography.bodySmall)
                Text("%.1f / %.0f МВт".format(u.loadMw, u.capacityMw))
            }
            Text(u.status.title, color = statusColor(u.status), style = MaterialTheme.typography.labelLarge)
        }
    }
}
