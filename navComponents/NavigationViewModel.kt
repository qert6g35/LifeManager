package optimologic.driver.navComponents

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import optimologic.driver.core.domain.interfaces.Logger
import optimologic.driver.core.domain.interfaces.NavigationEventHandler
import optimologic.driver.core.domain.interfaces.TripRepository
import optimologic.driver.core.domain.models.appHelpModels.LogEventType
import optimologic.driver.core.domain.models.navigationEventsTypes.TripNavigationEvent
import optimologic.driver.core.ui.navigation.FabObject
import optimologic.driver.core.ui.navigation.NavigationManager
import optimologic.driver.core.ui.navigation.ViewRoute
import optimologic.driver.navComponents.navOrchestration.ViewRoutesRegistry
import optimologic.driver.navComponents.navOrchestration.containsRoute
import optimologic.driver.trip.currentTripView.CurrentTripViewRoute
import optimologic.driver.trip.tripFab.TripFab
import javax.inject.Inject

@HiltViewModel
class NavigationViewModel
    @Inject
    constructor(
        private val navManager: NavigationManager,
        val navigationActionHandler: NavigationEventHandler,
        tripRepository: TripRepository,
        val logger: Logger,
        private val toggleDrawerFlow: MutableSharedFlow<Unit>,
    ) : ViewModel() {
        private val currentDestinationRoute: StateFlow<ViewRoute?> = navManager.getCurrentDestination()

        val showFab =
            currentDestinationRoute.map { ViewRoutesRegistry.routsWithFab.containsRoute(it) }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = false,
            )

        val hideSyncButton =
            combine(currentDestinationRoute, tripRepository.getTripInDelivery()) { viewRoute, tripInDelivery ->
                if (viewRoute is CurrentTripViewRoute && tripInDelivery?.isFullyDelivered == false) {
                    true
                } else {
                    ViewRoutesRegistry.hideSyncButtonViews.containsRoute(viewRoute)
                }
            }.stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = false,
            )

        val requestToggleDrawer: SharedFlow<Unit> = toggleDrawerFlow

        // ! : Implement logic for floating action button position (should be ever changed ?)
        private val _fabObject = MutableStateFlow<FabObject>(TripFab)
        val fabObject: StateFlow<FabObject> = _fabObject.asStateFlow()

        val onFavClick: () -> Unit = {
            logger.handleUserAction("User clicked Incoming/Current swapper button", LogEventType.Info)
            navigationActionHandler.handleTripNavigationEvent(
                TripNavigationEvent.NavigateFloatingActionButton,
            )
        }

        @OptIn(ExperimentalCoroutinesApi::class)
        val fabCurrentActive: StateFlow<Boolean> =
            currentDestinationRoute
                .mapLatest {
                    ViewRoutesRegistry.fabCurrentViews.containsRoute(it)
                }.stateIn(
                    viewModelScope,
                    SharingStarted.Lazily,
                    false,
                )

        @OptIn(ExperimentalCoroutinesApi::class)
        val fabIncomingActive: StateFlow<Boolean> =
            fabCurrentActive
                .mapLatest {
                    !it
                }.stateIn(
                    viewModelScope,
                    SharingStarted.Lazily,
                    false,
                )

        fun getStartingDestination(): ViewRoute = navManager.getStartingView()

        fun toggleDrawer() {
            viewModelScope.launch {
                toggleDrawerFlow.emit(Unit)
            }
        }

        fun throwLoggerError(message: String): Nothing = logger.handleCriticalError(message)
    }
