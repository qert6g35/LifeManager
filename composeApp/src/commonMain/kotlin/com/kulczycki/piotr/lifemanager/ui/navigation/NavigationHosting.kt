package com.kulczycki.piotr.lifemanager.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.kulczycki.piotr.lifemanager.session.UserSession
import com.kulczycki.piotr.lifemanager.ui.auth.AuthScreen
import com.kulczycki.piotr.lifemanager.ui.home.HomeView
import kotlinx.coroutines.flow.collect
import org.koin.compose.koinInject

@Composable
fun NavigationHosting(
    navController: NavHostController,
    navHandler: AppNavigationManager,
) {
    val userSession = koinInject<UserSession>()
    val loggedInUser by userSession.user.collectAsState()

    LaunchedEffect(navController, navHandler) {
        navHandler.setController(navController)
        navController.currentBackStackEntryFlow.collect { entry ->
            val destination =
                listOf(LoginViewRoute, HomeViewRoute)
                    .firstNotNullOfOrNull { it.formEntry(entry) }
                    ?: throw IllegalArgumentException("No ViewRoute found for ${entry.destination.route}.")
            navHandler.updateCurrentDestination(destination)
        }
    }

    NavHost(
        navController = navController,
        startDestination = navHandler.getStartingDestination().createRoute(),
    ) {
        composable(LoginViewRoute) { route ->
            check(route == LoginViewRoute) { "Unexpected route for login destination: $route" }
            AuthScreen(onLoginSuccess = navHandler::navigateAfterLogin)
        }

        composable(HomeViewRoute) { route ->
            check(route == HomeViewRoute) { "Unexpected route for home destination: $route" }
            HomeView(userName = loggedInUser?.name.orEmpty())
        }
    }
}
