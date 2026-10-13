package ua.kpi.tv33.tes.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ua.kpi.tv33.tes.ui.components.ScreenTitle

// Інформаційний екран про предметну галузь
@Composable
fun AboutScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        ScreenTitle("Про станцію")
        Card(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Застосунок веде облік енергетичних параметрів теплової " +
                    "електростанції на природному газі. Для кожного запису " +
                    "обчислюється електрична потужність за витратою газу, " +
                    "теплотворністю палива та ККД станції. Записи зберігаються " +
                    "у локальній базі даних і доступні в історії.",
                modifier = Modifier.padding(16.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Назад")
        }
    }
}
