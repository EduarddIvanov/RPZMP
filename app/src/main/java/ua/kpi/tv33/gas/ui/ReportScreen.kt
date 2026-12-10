package ua.kpi.tv33.gas.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReportScreen(vm: MonitorViewModel, s: MonitorState) {
    val save = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri -> if (uri != null) vm.savePdf(uri) }

    Column(
        modifier = Modifier.padding(12.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        SectionTitle("PDF-звіт про стан станції")
        Text("У звіт потрапляють таблиця показників (поточне, мін, середнє, макс), графіки динаміки, журнал перевищень і кількість фото та документів за об'єктами.")
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Записів у журналі вимірювань: ${s.logSize}")
                Text("Перевищень зафіксовано: ${s.alerts.size}")
                Text("Фото і документів: ${s.attachments.size}")
            }
        }
        Button(onClick = {
            val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
            save.launch("report_$stamp.pdf")
        }) { Text("Сформувати PDF") }
    }
}
