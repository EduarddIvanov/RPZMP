package ua.kpi.tv33.gas.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ua.kpi.tv33.gas.data.DataFormat
import ua.kpi.tv33.gas.data.statsByType

@Composable
fun DataScreen(vm: MonitorViewModel, s: MonitorState) {
    val exportCsv = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(DataFormat.CSV.mime)
    ) { uri -> if (uri != null) vm.export(uri, DataFormat.CSV) }
    val exportJson = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(DataFormat.JSON.mime)
    ) { uri -> if (uri != null) vm.export(uri, DataFormat.JSON) }
    val importer = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) vm.importFrom(uri) }

    val stats = remember(s.imported) { s.imported.statsByType() }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { SectionTitle("Експорт журналу вимірювань") }
        item { Text("Записів у журналі: ${s.logSize}") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { exportCsv.launch("measurements.csv") }) { Text("Експорт CSV") }
                Button(onClick = { exportJson.launch("measurements.json") }) { Text("Експорт JSON") }
            }
        }
        item { SectionTitle("Імпорт та аналіз") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { importer.launch(arrayOf("text/*", "application/json")) }) { Text("Імпорт файлу") }
                OutlinedButton(onClick = vm::clearImported) { Text("Очистити") }
            }
        }
        if (s.imported.isEmpty()) {
            item { Text("Файл ще не імпортовано") }
        } else {
            item { Text("Імпортовано записів: ${s.imported.size}") }
            items(stats.entries.toList(), key = { it.key.name }) { (type, st) ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(type.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Кількість: ${st.count}, мін: %.1f, середнє: %.1f, макс: %.1f %s"
                                .format(st.min, st.avg, st.max, type.unit)
                        )
                        val values = s.imported.filter { it.type == type }.sortedBy { it.time }.map { it.value }
                        LineChart(values, type.min, type.max, type.defaultLimit, type.composeColor())
                    }
                }
            }
        }
        item { Text("", modifier = Modifier.padding(16.dp)) }
    }
}
