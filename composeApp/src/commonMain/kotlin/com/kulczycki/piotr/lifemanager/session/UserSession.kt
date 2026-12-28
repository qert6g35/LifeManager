package com.kulczycki.piotr.lifemanager.session

import com.kulczycki.piotr.lifemanager.domainModels.User
import com.kulczycki.piotr.lifemanager.network.AuthClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

private data class SessionState(
    val user: User? = null,
    val token: String? = null,
) {
    val isLoggedIn: Boolean get() = user != null && token != null
}

class UserSession(
    private val authClient: AuthClient,
) {
    private val state = MutableStateFlow(SessionState())
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val isLoggedIn: StateFlow<Boolean> = state
        .map { it.isLoggedIn }
        .stateIn(scope, SharingStarted.Eagerly, false)
    val user: StateFlow<User?> = state
        .map { it.user }
        .stateIn(scope, SharingStarted.Eagerly, null)
    val token: StateFlow<String?> = state
        .map { it.token }
        .stateIn(scope, SharingStarted.Eagerly, null)

    suspend fun login(name: String, pin: String) {
        val response = authClient.login(name, pin)
        state.value = SessionState(user = User(name = response.name), token = response.token)
    }

    suspend fun register(name: String, pin: String) {
        authClient.register(name, pin)
        login(name, pin)
    }

    fun logout() {
        state.value = SessionState()
    }
}


