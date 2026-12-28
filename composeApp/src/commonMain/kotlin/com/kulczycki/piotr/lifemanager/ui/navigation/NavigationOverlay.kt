package com.kulczycki.piotr.lifemanager.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.kulczycki.piotr.lifemanager.session.UserSession
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavigationOverlay(content: @Composable () -> Unit) {
    val navigationManager = koinInject<AppNavigationManager>()
    val userSession = koinInject<UserSession>()
    val currentDestination by navigationManager.currentDestination.collectAsState()
    val loggedInUser by userSession.user.collectAsState()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val showNavigation = currentDestination == HomeViewRoute

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = showNavigation,
        drawerContent = {
            if (showNavigation) {
                ModalDrawerSheet {
                    Button(
                        modifier = Modifier.padding(16.dp),
                        onClick = {
                            scope.launch { drawerState.close() }
                            userSession.logout()
                            navigationManager.navigateAfterLogout()
                        },
                    ) {
                        Text("Wyloguj się")
                    }
                }
            }
        },
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                if (showNavigation) {
                    TopAppBar(
                        title = {
                            androidx.compose.foundation.layout.Column {
                                Text("Life Manager")
                                Text("Zalogowano jako ${loggedInUser?.name.orEmpty()}")
                            }
                        },
                        navigationIcon = {
                            TextButton(onClick = { scope.launch { drawerState.open() } }) {
                                Text("Menu")
                            }
                        },
                    )
                }
            },
        ) { innerPadding ->
            Box(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
            ) {
                content()
            }
        }
    }
}
