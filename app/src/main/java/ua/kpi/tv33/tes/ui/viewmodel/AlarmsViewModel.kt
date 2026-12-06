package ua.kpi.tv33.tes.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import ua.kpi.tv33.tes.data.TesRepository
import ua.kpi.tv33.tes.data.local.AlarmEntity

class AlarmsViewModel(private val repository: TesRepository) : ViewModel() {

    val alarms: StateFlow<List<AlarmEntity>> =
        repository.alarms().stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun clear() {
        viewModelScope.launch { repository.clearAlarms() }
    }
}
