package optimologic.driver.navComponents.navUiComponents

import androidx.compose.runtime.State
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import optimologic.driver.core.domain.interfaces.Logger
import optimologic.driver.core.domain.interfaces.NavigationEventHandler
import optimologic.driver.core.domain.models.appHelpModels.DEBOUNCE_TRIP_TYPE_SWITCHER
import optimologic.driver.core.domain.models.appHelpModels.LogEventType
import optimologic.driver.core.domain.models.appHelpModels.TripType
import optimologic.driver.core.domain.models.navigationEventsTypes.LoginProcessEvent
import optimologic.driver.core.ui.navigation.NavigationManager
import javax.inject.Inject

@HiltViewModel
class SideBarViewModel
    @Inject
    constructor(
        private val navigationManager: NavigationManager,
        private val toggleDrawerFlow: MutableSharedFlow<Unit>,
        private val logger: Logger,
        val navigationActionHandler: NavigationEventHandler,
        val scope: CoroutineScope,
    ) : ViewModel() {
        val tripTypeShown: State<TripType> = navigationManager.tripTypeShown
        var wasTripTypeToggled = false

        fun toggleTripTypeButton() =
            scope.launch {
                if (wasTripTypeToggled.not()) {
                    wasTripTypeToggled = true
                    toggleDrawerFlow.emit(Unit)
                    navigationManager.changeTripType()
                    delay(DEBOUNCE_TRIP_TYPE_SWITCHER)
                    wasTripTypeToggled = false
                }
            }

        fun toggleDrawer() =
            scope.launch {
                toggleDrawerFlow.emit(Unit)
            }

        fun sendLog() =
            viewModelScope.launch(Dispatchers.IO) {
                logger.sendSavedLogs()
            }

        fun about() =
            scope.launch {
                logger.handleUserAction("user side bar using About", LogEventType.Verbose)
                navigationActionHandler.handleShowAbout()
                toggleDrawer()
            }

        fun archivalTrips() {
            logger.handleUserAction("user side bar using archival trips", LogEventType.Verbose)
            navigationActionHandler.handleTripArchivalAction()
            toggleDrawer()
        }

        fun showLogOutDialog() {
            logger.handleUserAction("user side bar using logout", LogEventType.Verbose)
            navigationActionHandler.handleLoginProcessNavigation(LoginProcessEvent.ShowLogOutDialog)
            toggleDrawer()
        }
    }
