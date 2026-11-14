package ua.kpi.tv33.solar

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import ua.kpi.tv33.solar.ui.SolarApp
import ua.kpi.tv33.solar.ui.SolarViewModel
import ua.kpi.tv33.solar.ui.ViewModelFactory
import ua.kpi.tv33.solar.ui.theme.SolarForecastTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SolarForecastTheme {
                val vm: SolarViewModel = viewModel(factory = ViewModelFactory(applicationContext))
                // запитуємо дозвіл на доступ до місцезнаходження при старті
                val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestPermission()
                ) { /* результат не критичний: без дозволу GPS просто недоступний */ }
                LaunchedEffect(Unit) {
                    permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                }
                SolarApp(vm)
            }
        }
    }
}
