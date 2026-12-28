package optimologic.driver.navComponents.navUiComponents

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import optimologic.driver.core.domain.interfaces.Logger
import optimologic.driver.core.domain.interfaces.NavigationEventHandler
import optimologic.driver.core.domain.interfaces.TripRepository
import optimologic.driver.core.domain.interfaces.UserRepository
import optimologic.driver.core.domain.models.appHelpModels.LogEventType
import optimologic.driver.core.domain.models.appModels.User
import optimologic.driver.core.ui.navigation.NavigationManager
import optimologic.driver.core.ui.navigation.ViewRoute
import optimologic.driver.navComponents.navOrchestration.ViewRoutesRegistry
import optimologic.driver.navComponents.navOrchestration.containsRoute
import optimologic.driver.trip.currentTripView.CurrentTripViewRoute
import javax.inject.Inject

@HiltViewModel
class TopBarViewModel
    @Inject
    constructor(
        navManager: NavigationManager,
        private val navigationActionHandler: NavigationEventHandler,
        tripRepository: TripRepository,
        userRepository: UserRepository,
        private val toggleDrawerFlow: MutableSharedFlow<Unit>,
        private val logger: Logger,
    ) : ViewModel() {
        val user: StateFlow<User?> =
            userRepository
                .getFullUser()
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.Lazily,
                    initialValue = null,
                )

        private val currentDestinationRoute: StateFlow<ViewRoute?> = navManager.getCurrentDestination()

        val showTopBar =
            combine(currentDestinationRoute, tripRepository.getTripInDelivery()) { viewRoute, tripInDelivery ->
                if (viewRoute is CurrentTripViewRoute && tripInDelivery?.isFullyDelivered == false) {
                    false
                } else {
                    !ViewRoutesRegistry.routsWithoutTopBar.containsRoute(viewRoute)
                }
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = false,
            )

        val showBackButtonInTopAppBar =
            currentDestinationRoute.map { ViewRoutesRegistry.topBarBackActionViews.containsRoute(it) }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = false,
            )

        fun topBarNavigationAction() {
            if (showBackButtonInTopAppBar.value) {
                viewModelScope.launch {
                    logger.handleUserAction("user using top bar back action", LogEventType.Verbose)
                    navigationActionHandler.backAction()
                }
            } else {
                logger.handleUserAction("user using top bar back action", LogEventType.Verbose)
                viewModelScope.launch {
                    toggleDrawerFlow.emit(Unit)
                }
            }
        }
    }
