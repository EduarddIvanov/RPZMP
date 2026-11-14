package ua.kpi.tv33.solar.ui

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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import ua.kpi.tv33.solar.data.model.SolarForecast
import ua.kpi.tv33.solar.data.model.SolarStation

// Головний Composable: показує логін або список станцій/прогнозів,
// повідомлення про помилки виводить через Snackbar (централізовано зі стану).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolarApp(viewModel: SolarViewModel) {
    val state by viewModel.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    // показуємо помилку, щойно вона зʼявляється у стані
    androidx.compose.runtime.LaunchedEffect(state.message) {
        state.message?.let {
            snackbar.showSnackbar(it)
            viewModel.messageShown()
        }
    }

    val title = when {
        !state.authorized -> "Вхід"
        state.selectedStation != null -> "Прогнози: ${state.selectedStation!!.name}"
        else -> "Сонячні станції"
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(title) }) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            when {
                !state.authorized -> LoginScreen(state.loading) { l, p -> viewModel.login(l, p) }
                state.selectedStation != null -> ForecastScreen(
                    loading = state.loading,
                    forecasts = state.forecasts,
                    onBack = viewModel::clearForecasts,
                )
                else -> StationScreen(
                    loading = state.loading,
                    stations = state.stations,
                    onRefresh = viewModel::loadStations,
                    onSelect = viewModel::loadForecasts,
                )
            }
        }
    }
}

@Composable
private fun LoginScreen(loading: Boolean, onLogin: (String, String) -> Unit) {
    var login by remember { mutableStateOf("admin") }
    var password by remember { mutableStateOf("admin") }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Токен-автентифікація", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(login, { login = it }, label = { Text("Логін") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(
            password, { password = it }, label = { Text("Пароль") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
        )
        Button(onClick = { onLogin(login, password) }, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
            Text("Увійти")
        }
        if (loading) CircularProgressIndicator()
        Text("Підказка: admin / admin", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun StationScreen(
    loading: Boolean,
    stations: List<SolarStation>,
    onRefresh: () -> Unit,
    onSelect: (SolarStation) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        Button(onClick = onRefresh, enabled = !loading) { Text("Оновити список") }
        if (loading) CircularProgressIndicator(Modifier.padding(top = 12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 12.dp)) {
            items(stations) { s ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(s.name, style = MaterialTheme.typography.titleMedium)
                        Text(s.location)
                        Text("Потужність: ${s.capacityKw} кВт")
                        TextButton(onClick = { onSelect(s) }) { Text("Прогнози") }
                    }
                }
            }
        }
    }
}

@Composable
private fun ForecastScreen(loading: Boolean, forecasts: List<SolarForecast>, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        TextButton(onClick = onBack) { Text("← До списку станцій") }
        if (loading) CircularProgressIndicator()
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(forecasts) { f ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(f.date, style = MaterialTheme.typography.titleSmall)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Потужність: %.1f кВт".format(f.predictedKw))
                            Text("Хмарність: ${f.cloudCover}%")
                        }
                        Text("Температура: %.1f °C".format(f.temperature))
                    }
                }
            }
        }
    }
}
