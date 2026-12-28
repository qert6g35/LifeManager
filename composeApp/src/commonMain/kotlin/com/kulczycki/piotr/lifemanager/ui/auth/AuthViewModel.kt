package com.kulczycki.piotr.lifemanager.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kulczycki.piotr.lifemanager.session.UserSession
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AuthDestination {
    Login,
    Registration,
}

data class AuthUiState(
    val destination: AuthDestination = AuthDestination.Login,
    val name: String = "",
    val pin: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val loggedInUserName: String? = null,
)

class AuthViewModel(
    private val userSession: UserSession,
) : ViewModel() {
    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = combine(_state, userSession.user) { uiState, user ->
        uiState.copy(loggedInUserName = user?.name)
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        _state.value.copy(loggedInUserName = userSession.user.value?.name),
    )

    fun showLogin() {
        _state.update { it.copy(destination = AuthDestination.Login, error = null) }
    }

    fun showRegistration() {
        _state.update { it.copy(destination = AuthDestination.Registration, error = null) }
    }

    fun updateName(name: String) {
        _state.update { it.copy(name = name, error = null) }
    }

    fun updatePin(pin: String) {
        _state.update { it.copy(pin = pin, error = null) }
    }

    fun login(onSuccess: () -> Unit = {}) = submit(onSuccess) { name, pin -> userSession.login(name, pin) }

    fun register(onSuccess: () -> Unit = {}) = submit(onSuccess) { name, pin -> userSession.register(name, pin) }

    private fun submit(onSuccess: () -> Unit, action: suspend (String, String) -> Unit) {
        val current = _state.value
        if (current.isLoading || current.name.isBlank() || current.pin.isBlank()) return

        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            var succeeded = false
            try {
                action(current.name, current.pin)
                succeeded = true
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (error: Exception) {
                Napier.e("Failed to submit auth request, e: ${error.localizedMessage}", error)
                _state.update { it.copy(error = error.localizedMessage ?: "Wystąpił błąd") }
            } finally {
                _state.update { it.copy(isLoading = false) }
                if (succeeded) {
                    onSuccess()
                }
            }
        }
    }
}
