package ua.kpi.tv33.tes.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import ua.kpi.tv33.tes.data.TesRepository
import ua.kpi.tv33.tes.data.remote.NetworkResult

data class AuthState(
    val login: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val loggedIn: Boolean = false
)

class AuthViewModel(private val repository: TesRepository) : ViewModel() {

    private val _state = MutableStateFlow(AuthState(loggedIn = repository.isLoggedIn))
    val state: StateFlow<AuthState> = _state.asStateFlow()

    fun onLogin(v: String) = _state.update { it.copy(login = v, error = null) }
    fun onPassword(v: String) = _state.update { it.copy(password = v, error = null) }

    fun submit() {
        val s = _state.value
        if (s.login.isBlank() || s.password.isBlank()) {
            _state.update { it.copy(error = "Введіть логін і пароль") }
            return
        }
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val r = repository.login(s.login, s.password)) {
                is NetworkResult.Success -> _state.update { it.copy(loading = false, loggedIn = true, password = "") }
                is NetworkResult.Error -> _state.update { it.copy(loading = false, error = r.message) }
            }
        }
    }

    fun logout() {
        repository.logout()
        _state.value = AuthState()
    }
}
