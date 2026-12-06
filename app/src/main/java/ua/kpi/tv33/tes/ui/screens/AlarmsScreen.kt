package ua.kpi.tv33.tes.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ua.kpi.tv33.tes.ui.components.EmptyText
import ua.kpi.tv33.tes.ui.components.SectionTitle
import ua.kpi.tv33.tes.ui.components.formatTime
import ua.kpi.tv33.tes.ui.theme.AlarmRed
import ua.kpi.tv33.tes.ui.viewmodel.AlarmsViewModel

@Composable
fun AlarmsScreen(vm: AlarmsViewModel) {
    val alarms by vm.alarms.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionTitle("Журнал перевищень (${alarms.size})", Modifier.weight(1f))
                if (alarms.isNotEmpty()) TextButton(onClick = vm::clear) { Text("Очистити") }
            }
        }
        if (alarms.isEmpty()) item { EmptyText("Перевищень не зафіксовано") }
        items(alarms, key = { it.id }) { a ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(a.sensor, style = MaterialTheme.typography.titleSmall)
                    Text(
                        "Значення %.1f %s при порозі %.1f %s".format(a.value, a.unit, a.limit, a.unit),
                        color = AlarmRed
                    )
                    Text(formatTime(a.timestamp), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
