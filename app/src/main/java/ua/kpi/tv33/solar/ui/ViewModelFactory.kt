package ua.kpi.tv33.solar.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ua.kpi.tv33.solar.data.LocationProvider
import ua.kpi.tv33.solar.data.ServiceLocator

class ViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SolarViewModel(
            ServiceLocator.provideRepository(context),
            LocationProvider(context),
        ) as T
    }
}
