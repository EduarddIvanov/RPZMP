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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ua.kpi.tv33.tes.data.local.ReadingEntity
import ua.kpi.tv33.tes.ui.components.EmptyText
import ua.kpi.tv33.tes.ui.components.LineChart
import ua.kpi.tv33.tes.ui.components.SectionTitle
import ua.kpi.tv33.tes.ui.components.StatCard
import ua.kpi.tv33.tes.ui.components.formatTime
import ua.kpi.tv33.tes.ui.theme.NormalGreen
import ua.kpi.tv33.tes.ui.viewmodel.JournalViewModel

private val unitNames = listOf("ГТУ-1", "ГТУ-2", "ГТУ-3", "ПТ-1")

@Composable
fun JournalScreen(vm: JournalViewModel) {
    val form by vm.form.collectAsState()
    val readings by vm.readings.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionTitle("Новий запис журналу") }
        item {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                unitNames.forEach { n ->
                    FilterChip(
                        selected = form.unitName == n,
                        onClick = { vm.update { it.copy(unitName = n) } },
                        label = { Text(n) }
                    )
                }
            }
        }
        item {
            NumberField("Витрата газу, м³/год", form.gasFlow, form.validation.gasFlowError) { v ->
                vm.update { it.copy(gasFlow = v) }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberField("Теплота згоряння, МДж/м³", form.heatValue, form.validation.heatValueError, Modifier.weight(1f)) { v ->
                    vm.update { it.copy(heatValue = v) }
                }
                NumberField("ККД, %", form.efficiency, form.validation.efficiencyError, Modifier.weight(1f)) { v ->
                    vm.update { it.copy(efficiency = v) }
                }
            }
        }
        item {
            OutlinedTextField(
                value = form.note,
                onValueChange = { v -> vm.update { it.copy(note = v) } },
                label = { Text("Примітка") },
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    form.previewPower?.let { "Розрахункова потужність: %.2f МВт".format(it) } ?: "Заповніть поля для розрахунку",
                    modifier = Modifier.weight(1f)
                )
                Button(onClick = vm::save) { Text("Зберегти") }
            }
            if (form.saved) Text("Запис збережено", color = NormalGreen)
        }

        if (readings.isNotEmpty()) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard("Записів", readings.size.toString(), Modifier.weight(1f))
                    StatCard("Сер. потужність", "%.1f МВт".format(readings.map { it.powerMw }.average()), Modifier.weight(1f))
                    StatCard("CO₂", "%.1f т/год".format(readings.map { it.co2Tons }.average()), Modifier.weight(1f))
                }
            }
            item { SectionTitle("Потужність за записами, МВт") }
            item {
                val values = readings.reversed().map { it.powerMw.toFloat() }
                Card(modifier = Modifier.fillMaxWidth()) {
                    LineChart(
                        values = values,
                        min = 0f,
                        max = (values.maxOrNull() ?: 1f) * 1.2f,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }

        item { SectionTitle("Історія (${readings.size})") }
        if (readings.isEmpty()) item { EmptyText("Журнал порожній") }
        items(readings, key = { it.id }) { r -> ReadingCard(r) { vm.delete(r) } }
    }
}

@Composable
private fun NumberField(
    label: String,
    value: String,
    error: String?,
    modifier: Modifier = Modifier.fillMaxWidth(),
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        isError = error != null,
        supportingText = { if (error != null) Text(error) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        singleLine = true,
        modifier = modifier
    )
}

@Composable
private fun ReadingCard(r: ReadingEntity, onDelete: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("${r.unitName}: %.2f МВт".format(r.powerMw), style = MaterialTheme.typography.titleMedium)
                Text(formatTime(r.timestamp), style = MaterialTheme.typography.bodySmall)
                Text("Газ %.0f м³/год, Q = %.1f МДж/м³, ККД %.0f%%".format(r.gasFlow, r.heatValue, r.efficiency))
                Text("CO₂: %.2f т/год".format(r.co2Tons))
                if (r.note.isNotEmpty()) Text(r.note, style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, contentDescription = "Видалити") }
        }
    }
}
