package com.kulczycki.piotr.lifemanager.ui.navigation

import androidx.navigation.NavBackStackEntry
import androidx.navigation.NamedNavArgument

object AppRoutes {
    const val Login = "login"
    const val Home = "home"
}

object LoginViewRoute : ViewRoute {
    override val route: String = AppRoutes.Login

    override fun createRoute(): String = route

    override fun formEntry(entry: NavBackStackEntry): ViewRoute? =
        this.takeIf { entry.destination.route == route }

    override fun getArgs(): List<NamedNavArgument> = emptyList()
}

object HomeViewRoute : ViewRoute {
    override val route: String = AppRoutes.Home

    override fun createRoute(): String = route

    override fun formEntry(entry: NavBackStackEntry): ViewRoute? =
        this.takeIf { entry.destination.route == route }

    override fun getArgs(): List<NamedNavArgument> = emptyList()
}
