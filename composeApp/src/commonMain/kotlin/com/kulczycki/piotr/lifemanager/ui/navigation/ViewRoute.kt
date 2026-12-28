package com.kulczycki.piotr.lifemanager.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NamedNavArgument
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDeepLink
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable as navigationComposable
import androidx.navigation.compose.dialog as navigationDialog

interface ViewRoute {
    val route: String

    fun createRoute(): String

    fun formEntry(entry: NavBackStackEntry): ViewRoute?

    fun getArgs(): List<NamedNavArgument>
}

@Suppress("ComposableNaming")
fun NavGraphBuilder.composable(
    route: ViewRoute,
    deepLinks: List<NavDeepLink> = emptyList(),
    content: @Composable (ViewRoute) -> Unit,
) {
    navigationComposable(
        route = route.route,
        arguments = route.getArgs(),
        deepLinks = deepLinks,
    ) { entry ->
        val viewRoute =
            route.formEntry(entry)
                ?: throw IllegalArgumentException("Failed to parse navigation arguments for route ${route.route}.")
        content(viewRoute)
    }
}

fun NavGraphBuilder.dialog(
    route: ViewRoute,
    deepLinks: List<NavDeepLink> = emptyList(),
    dialogProperties: DialogProperties =
        DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
        ),
    content: @Composable (ViewRoute) -> Unit,
) {
    navigationDialog(
        route = route.route,
        arguments = route.getArgs(),
        deepLinks = deepLinks,
        dialogProperties = dialogProperties,
    ) { entry ->
        val viewRoute =
            route.formEntry(entry)
                ?: throw IllegalArgumentException("Failed to parse navigation arguments for route ${route.route}.")
        content(viewRoute)
    }
}
