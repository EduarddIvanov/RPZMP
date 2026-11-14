package ua.kpi.tv33.solar.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ua.kpi.tv33.solar.data.model.SolarForecast
import ua.kpi.tv33.solar.data.model.SolarStation
import ua.kpi.tv33.solar.data.model.SortOrder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SolarApp(viewModel: SolarViewModel) {
    val state by viewModel.state.collectAsState()
    val stations by viewModel.visibleStations.collectAsState()
    val query by viewModel.query.collectAsState()
    val sort by viewModel.sort.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.message) {
        state.message?.let { snackbar.showSnackbar(it); viewModel.messageShown() }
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
                state.selectedStation != null -> ForecastScreen(state.forecasts, viewModel::back)
                else -> StationScreen(
                    loading = state.loading,
                    stations = stations,
                    query = query,
                    sort = sort,
                    myLocation = state.myLocation,
                    onQuery = viewModel::setQuery,
                    onSort = viewModel::setSort,
                    onSelect = viewModel::loadForecasts,
                    onLocate = viewModel::requestLocation,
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
        OutlinedTextField(password, { password = it }, label = { Text("Пароль") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = { onLogin(login, password) }, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
            Text("Увійти")
        }
        if (loading) CircularProgressIndicator()
        Text("Підказка: admin / admin", style = MaterialTheme.typography.bodySmall)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StationScreen(
    loading: Boolean,
    stations: List<SolarStation>,
    query: String,
    sort: SortOrder,
    myLocation: Pair<Double, Double>?,
    onQuery: (String) -> Unit,
    onSort: (SortOrder) -> Unit,
    onSelect: (SolarStation) -> Unit,
    onLocate: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        // пошук - змінює Flow query, список оновлюється реактивно
        OutlinedTextField(
            value = query, onValueChange = onQuery,
            label = { Text("Пошук за назвою або локацією") },
            modifier = Modifier.fillMaxWidth(),
        )
        // сортування
        Row(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(sort == SortOrder.NAME, { onSort(SortOrder.NAME) }, label = { Text("За назвою") })
            FilterChip(sort == SortOrder.CAPACITY_DESC, { onSort(SortOrder.CAPACITY_DESC) }, label = { Text("Потужність ↓") })
            FilterChip(sort == SortOrder.CAPACITY_ASC, { onSort(SortOrder.CAPACITY_ASC) }, label = { Text("Потужність ↑") })
        }
        Button(onClick = onLocate) { Text("Моє місцезнаходження (GPS)") }
        MapView(stations, myLocation)
        if (loading) CircularProgressIndicator(Modifier.padding(top = 8.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
            items(stations) { s ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text(s.name, style = MaterialTheme.typography.titleMedium)
                        Text("${s.location} (${s.lat}, ${s.lon})")
                        Text("Потужність: ${s.capacityKw} кВт")
                        TextButton(onClick = { onSelect(s) }) { Text("Прогнози") }
                    }
                }
            }
        }
    }
}

// Спрощена мапа: станції та GPS-точка розміщуються за координатами на Canvas.
@Composable
private fun MapView(stations: List<SolarStation>, myLocation: Pair<Double, Double>?) {
    if (stations.isEmpty()) return
    val lats = stations.map { it.lat } + listOfNotNull(myLocation?.first)
    val lons = stations.map { it.lon } + listOfNotNull(myLocation?.second)
    val minLat = lats.min(); val maxLat = lats.max()
    val minLon = lons.min(); val maxLon = lons.max()
    Card(Modifier.fillMaxWidth().height(160.dp).padding(vertical = 8.dp)) {
        Canvas(Modifier.fillMaxSize().padding(12.dp)) {
            fun toX(lon: Double) = if (maxLon == minLon) size.width / 2
                else ((lon - minLon) / (maxLon - minLon) * size.width).toFloat()
            fun toY(lat: Double) = if (maxLat == minLat) size.height / 2
                else (size.height - (lat - minLat) / (maxLat - minLat) * size.height).toFloat()
            stations.forEach {
                drawCircle(Color(0xFFF59E0B), 12f, Offset(toX(it.lon), toY(it.lat)))
            }
            myLocation?.let {
                drawCircle(Color(0xFF2563EB), 14f, Offset(toX(it.second), toY(it.first)))
            }
        }
    }
}

@Composable
private fun ForecastScreen(forecasts: List<SolarForecast>, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        TextButton(onClick = onBack) { Text("← До списку станцій") }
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
