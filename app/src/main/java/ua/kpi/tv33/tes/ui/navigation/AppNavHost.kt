package ua.kpi.tv33.tes.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import ua.kpi.tv33.tes.ui.screens.AboutScreen
import ua.kpi.tv33.tes.ui.screens.AddReadingScreen
import ua.kpi.tv33.tes.ui.screens.HistoryScreen
import ua.kpi.tv33.tes.ui.screens.MenuScreen
import ua.kpi.tv33.tes.ui.viewmodel.StationViewModel

// Навігаційний граф: головне меню та переходи між екранами
@Composable
fun AppNavHost(
    viewModel: StationViewModel,
    navController: NavHostController = rememberNavController()
) {
    NavHost(navController = navController, startDestination = Screen.Menu.route) {

        composable(Screen.Menu.route) {
            MenuScreen(onNavigate = { navController.navigate(it.route) })
        }

        composable(Screen.AddReading.route) {
            AddReadingScreen(
                viewModel = viewModel,
                onSaved = { navController.navigate(Screen.History.route) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Screen.History.route) {
            HistoryScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
        }

        composable(Screen.About.route) {
            AboutScreen(onBack = { navController.popBackStack() })
        }
    }
}
