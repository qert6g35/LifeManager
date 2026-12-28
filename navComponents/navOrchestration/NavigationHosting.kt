package optimologic.driver.navComponents.navOrchestration

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import optimologic.driver.auth.AuthViewAggregator
import optimologic.driver.core.domain.interfaces.NavigationEventHandler
import optimologic.driver.core.ui.navigation.CoreUiViewAggregator
import optimologic.driver.core.ui.navigation.SetUpNavigation
import optimologic.driver.localtrip.LocalTripViewAggregator
import optimologic.driver.navComponents.NavigationViewModel
import optimologic.driver.trip.TripViewAggregator

@Composable
fun NavigationHosting(
    navController: NavHostController,
    navManager: NavigationEventHandler,
    viewModel: NavigationViewModel = hiltViewModel(),
) {
    NavHost(
        navController = navController,
        startDestination = viewModel.getStartingDestination().createRoute(), // Replace with your actual start destination
    ) {
        // LOGIN

        SetUpNavigation(AuthViewAggregator, navManager, viewModel.logger)

        // TRIP

        SetUpNavigation(TripViewAggregator, navManager, viewModel.logger)

        // LOCAL TRIP

        SetUpNavigation(LocalTripViewAggregator, navManager, viewModel.logger)

        // OTHER - COMMON

        SetUpNavigation(CoreUiViewAggregator, navManager, viewModel.logger)
    }
}
