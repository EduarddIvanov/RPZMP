package ua.kpi.tv33.tes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import ua.kpi.tv33.tes.ui.navigation.AppNavHost
import ua.kpi.tv33.tes.ui.theme.TeplovaESTheme
import ua.kpi.tv33.tes.ui.viewmodel.StationViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repository = (application as TesApplication).repository

        setContent {
            TeplovaESTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val viewModel: StationViewModel = viewModel(
                        factory = StationViewModel.Factory(repository)
                    )
                    AppNavHost(viewModel = viewModel)
                }
            }
        }
    }
}
