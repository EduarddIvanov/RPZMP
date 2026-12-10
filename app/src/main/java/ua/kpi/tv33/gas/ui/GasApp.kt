package ua.kpi.tv33.gas.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import ua.kpi.tv33.gas.data.SensorType

private val tabs = listOf("Монітор", "Дані", "Файли", "PDF", "Ресурси")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GasApp(vm: MonitorViewModel) {
    val s by vm.state.collectAsState()
    var tab by remember { mutableIntStateOf(0) }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(s.message) {
        s.message?.let {
            snackbar.showSnackbar(it)
            vm.clearMessage()
        }
    }

    CompositionLocalProvider(LocalAnimations provides !s.powerSave) {
        Scaffold(
            topBar = { CenterAlignedTopAppBar(title = { Text("Моніторинг ТЕС на газі") }) },
            snackbarHost = { SnackbarHost(snackbar) }
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                TabRow(selectedTabIndex = tab) {
                    tabs.forEachIndexed { i, title ->
                        Tab(
                            selected = tab == i,
                            onClick = { tab = i },
                            text = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                        )
                    }
                }
                StatusBanner(s)
                Crossfade(targetState = tab, label = "tabs") { current ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        when (current) {
                            0 -> MonitorScreen(vm, s)
                            1 -> DataScreen(vm, s)
                            2 -> FilesScreen(vm, s)
                            3 -> ReportScreen(vm, s)
                            else -> ResourcesScreen(vm, s)
                        }
                    }
                }
            }
        }
    }
}

// Смуга з'являється з анімацією, коли є перевищення порогів або ввімкнено економний режим
@Composable
private fun StatusBanner(s: MonitorState) {
    val alarms = SensorType.values().count { s.isAlarm(it) }
    AnimatedVisibility(
        visible = alarms > 0 || s.powerSave,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (alarms > 0) Color(0xFFD32F2F) else Color(0xFF546E7A))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val text = buildList {
                if (alarms > 0) add("Перевищення порогів: $alarms")
                if (s.powerSave) add("Економний режим")
            }.joinToString(". ")
            Text(text, color = Color.White)
        }
    }
}
