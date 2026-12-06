@file:OptIn(ExperimentalMaterial3Api::class)

package ua.kpi.tv33.tes.ui.navigation

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import ua.kpi.tv33.tes.ui.screens.AlarmsScreen
import ua.kpi.tv33.tes.ui.screens.JournalScreen
import ua.kpi.tv33.tes.ui.screens.LoginScreen
import ua.kpi.tv33.tes.ui.screens.MonitorScreen
import ua.kpi.tv33.tes.ui.screens.UnitsScreen
import ua.kpi.tv33.tes.ui.viewmodel.AppViewModelProvider
import ua.kpi.tv33.tes.ui.viewmodel.AuthViewModel

@Composable
fun TesApp() {
    val nav = rememberNavController()
    // ViewModel прив'язані до Activity, щоб дані не губились при переході між вкладками
    val owner = LocalContext.current as ComponentActivity
    val authVm: AuthViewModel = viewModel(viewModelStoreOwner = owner, factory = AppViewModelProvider.Factory)
    val auth by authVm.state.collectAsState()

    val backStack by nav.currentBackStackEntryAsState()
    val current = Screen.tabs.find { it.route == backStack?.destination?.route }

    LaunchedEffect(auth.loggedIn) {
        if (auth.loggedIn && backStack?.destination?.route == Screen.Login.route) {
            nav.navigate(Screen.Monitor.route) { popUpTo(Screen.Login.route) { inclusive = true } }
        }
    }

    Scaffold(
        topBar = {
            if (current != null) {
                CenterAlignedTopAppBar(
                    title = { Text(current.title) },
                    actions = {
                        IconButton(onClick = {
                            authVm.logout()
                            nav.navigate(Screen.Login.route) { popUpTo(0) }
                        }) { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Вийти") }
                    }
                )
            }
        },
        bottomBar = {
            if (current != null) {
                NavigationBar {
                    Screen.tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = tab == current,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon!!, contentDescription = tab.title) },
                            label = { Text(tab.title) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(nav, startDestination = Screen.Login.route, modifier = Modifier.padding(padding)) {
            composable(Screen.Login.route) {
                LoginScreen(auth, authVm::onLogin, authVm::onPassword, authVm::submit)
            }
            composable(Screen.Monitor.route) {
                MonitorScreen(viewModel(viewModelStoreOwner = owner, factory = AppViewModelProvider.Factory))
            }
            composable(Screen.Units.route) {
                UnitsScreen(viewModel(viewModelStoreOwner = owner, factory = AppViewModelProvider.Factory))
            }
            composable(Screen.Journal.route) {
                JournalScreen(viewModel(viewModelStoreOwner = owner, factory = AppViewModelProvider.Factory))
            }
            composable(Screen.Alarms.route) {
                AlarmsScreen(viewModel(viewModelStoreOwner = owner, factory = AppViewModelProvider.Factory))
            }
        }
    }
}
