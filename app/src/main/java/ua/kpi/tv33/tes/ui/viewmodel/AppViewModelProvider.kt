package ua.kpi.tv33.tes.ui.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ua.kpi.tv33.tes.AppContainer
import ua.kpi.tv33.tes.TesApplication

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer { AuthViewModel(container().repository) }
        initializer { UnitsViewModel(container().repository) }
        initializer { JournalViewModel(container().repository) }
        initializer { AlarmsViewModel(container().repository) }
        initializer {
            val c = container()
            MonitorViewModel(c.sensorSource.readings(), c.notifier, c.repository)
        }
    }

    private fun CreationExtras.container(): AppContainer = (this[APPLICATION_KEY] as TesApplication).container
}
