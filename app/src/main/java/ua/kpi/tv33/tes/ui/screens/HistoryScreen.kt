package ua.kpi.tv33.tes.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ua.kpi.tv33.tes.data.StationReading
import ua.kpi.tv33.tes.ui.components.ScreenTitle
import ua.kpi.tv33.tes.ui.viewmodel.StationViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Екран історії: список збережених записів з бази
@Composable
fun HistoryScreen(viewModel: StationViewModel, onBack: () -> Unit) {
    val readings by viewModel.readings.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        ScreenTitle("Історія записів")

        if (readings.isEmpty()) {
            Text("Записів ще немає. Додайте перший на екрані форми.")
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Усього записів: ${readings.size}")
                TextButton(onClick = { viewModel.clearHistory() }) { Text("Очистити") }
            }
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                items(readings, key = { it.id }) { reading ->
                    ReadingCard(reading = reading, onDelete = { viewModel.delete(reading) })
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Назад")
        }
    }
}

private val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("uk"))

@Composable
private fun ReadingCard(reading: StationReading, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(reading.stationName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(
                    "%.1f МВт".format(reading.power),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Газ: %.0f тис. м³/год · Qₙ: %.0f МДж/м³ · ККД: %.0f %%"
                    .format(reading.gasFlow, reading.heatValue, reading.efficiency),
                fontSize = 13.sp
            )
            Text(dateFormat.format(Date(reading.createdAt)), fontSize = 12.sp)
            TextButton(onClick = onDelete) { Text("Видалити") }
        }
    }
}
