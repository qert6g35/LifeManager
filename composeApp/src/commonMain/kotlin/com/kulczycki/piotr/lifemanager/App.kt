package com.kulczycki.piotr.lifemanager

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.kulczycki.piotr.lifemanager.ui.navigation.AppNavigationManager
import com.kulczycki.piotr.lifemanager.ui.navigation.NavigationHosting
import com.kulczycki.piotr.lifemanager.ui.navigation.NavigationOverlay
import io.github.aakira.napier.Napier
import org.koin.compose.koinInject

@Composable
fun App() {
    Napier.i { "App started" }

    val navController = rememberNavController()
    val navHandler = koinInject<AppNavigationManager>()

    MaterialTheme {
        NavigationOverlay {
            NavigationHosting(navController, navHandler)
        }
    }
}
