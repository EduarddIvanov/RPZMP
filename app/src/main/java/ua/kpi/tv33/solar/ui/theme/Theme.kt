package ua.kpi.tv33.solar.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFFF59E0B),
    secondary = Color(0xFF0EA5E9),
)
private val DarkColors = darkColorScheme(
    primary = Color(0xFFFBBF24),
    secondary = Color(0xFF38BDF8),
)

@Composable
fun SolarForecastTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
