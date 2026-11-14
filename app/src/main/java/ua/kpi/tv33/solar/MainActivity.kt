package ua.kpi.tv33.solar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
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
                SolarApp(vm)
            }
        }
    }
}
