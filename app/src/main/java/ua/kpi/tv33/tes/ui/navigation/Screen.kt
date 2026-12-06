package ua.kpi.tv33.tes.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    object Login : Screen("login", "Вхід")
    object Monitor : Screen("monitor", "Моніторинг", Icons.Default.Home)
    object Units : Screen("units", "Енергоблоки", Icons.Default.Build)
    object Journal : Screen("journal", "Журнал", Icons.Default.Edit)
    object Alarms : Screen("alarms", "Аварії", Icons.Default.Warning)

    companion object {
        val tabs = listOf(Monitor, Units, Journal, Alarms)
    }
}
