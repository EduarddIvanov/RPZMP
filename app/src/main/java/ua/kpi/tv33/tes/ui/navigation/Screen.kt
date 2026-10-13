package ua.kpi.tv33.tes.ui.navigation

// Маршрути застосунку. sealed class робить навігацію безпечною
sealed class Screen(val route: String, val title: String) {
    data object Menu : Screen("menu", "Головне меню")
    data object AddReading : Screen("add", "Новий запис")
    data object History : Screen("history", "Історія записів")
    data object About : Screen("about", "Про станцію")
}
