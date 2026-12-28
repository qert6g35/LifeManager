package com.kulczycki.piotr.lifemanager.ui.navigation

import androidx.navigation.NavHostController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface AppNavigationManager {
    val currentDestination: StateFlow<ViewRoute>

    fun setController(navController: NavHostController)

    fun updateCurrentDestination(destination: ViewRoute)

    fun getStartingDestination(): ViewRoute

    fun navigateTo(destination: ViewRoute, clearBackStack: Boolean = false)

    fun navigateBack(): Boolean

    fun navigateAfterLogin()

    fun navigateAfterLogout()
}

class AppNavigationManagerImpl : AppNavigationManager {
    private var navController: NavHostController? = null
    private val _currentDestination = MutableStateFlow<ViewRoute>(LoginViewRoute)

    override val currentDestination: StateFlow<ViewRoute> = _currentDestination.asStateFlow()

    override fun setController(navController: NavHostController) {
        this.navController = navController
    }

    override fun updateCurrentDestination(destination: ViewRoute) {
        _currentDestination.value = destination
    }

    override fun getStartingDestination(): ViewRoute = LoginViewRoute

    override fun navigateTo(destination: ViewRoute, clearBackStack: Boolean) {
        checkNotNull(navController) { "Navigation controller has not been initialized." }
            .navigate(destination.createRoute()) {
                if (clearBackStack) {
                    popUpTo(0) { inclusive = true }
                }
                launchSingleTop = true
            }
    }

    override fun navigateBack(): Boolean = checkNotNull(navController) {
        "Navigation controller has not been initialized."
    }.popBackStack()

    override fun navigateAfterLogin() {
        navigateTo(HomeViewRoute, clearBackStack = true)
    }

    override fun navigateAfterLogout() {
        navigateTo(LoginViewRoute, clearBackStack = true)
    }
}
