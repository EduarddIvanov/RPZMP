package ua.kpi.tv33.solar.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import ua.kpi.tv33.solar.data.ServiceLocator

// Фабрика, що передає Repository у ViewModel (без сторонніх DI-бібліотек).
class ViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val repository = ServiceLocator.provideRepository(context)
        return SolarViewModel(repository) as T
    }
}
