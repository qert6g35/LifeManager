package optimologic.driver.navComponents.navOrchestration

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import kotlinx.coroutines.launch
import optimologic.driver.core.ui.definedAppConstants.Measure
import optimologic.driver.core.ui.definedAppConstants.dp
import optimologic.driver.core.ui.syncComponents.SyncTopFab
import optimologic.driver.navComponents.NavigationViewModel
import optimologic.driver.navComponents.navUiComponents.SideBar
import optimologic.driver.navComponents.navUiComponents.TopBar

@Composable
fun NavigationOverlay(
    viewModel: NavigationViewModel = hiltViewModel(),
    content: @Composable () -> Unit,
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val fab by viewModel.fabObject.collectAsState()
    val showFab by viewModel.showFab.collectAsState()
    val scope = rememberCoroutineScope()
    val hideSynchButton by viewModel.hideSyncButton.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.requestToggleDrawer.collect {
            scope.launch {
                if (drawerState.isOpen) {
                    drawerState.close()
                } else if (drawerState.isClosed) {
                    drawerState.open()
                }
            }
        }
    }
    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {
            Box(Modifier.fillMaxSize()) {
                SideBar()
            }
        },
    ) {
        Scaffold(
            topBar = { TopBar() },
            floatingActionButton = {
                if (showFab) {
                    fab.composable(
                        viewModel.onFavClick,
                        viewModel.fabIncomingActive.collectAsState(),
                        viewModel.fabCurrentActive.collectAsState(),
                    )
                }
            },
            floatingActionButtonPosition = fab.position, // ! implement logic for floating action button position
        ) { innerPadding ->
            Box(Modifier.fillMaxSize().padding(innerPadding)) {
                content()
                if (hideSynchButton.not()) {
                    Column(
                        Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Top,
                    ) {
                        Spacer(Modifier.height(Measure.S50.dp))
                        SyncTopFab()
                    }
                }
            }
        }
    }
}
