package optimologic.driver.navComponents.navOrchestration

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.edit
import androidx.navigation.NavHostController
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import optimologic.driver.auth.failedSendingToken.FailedSendingTokenViewRoute
import optimologic.driver.auth.logInOut.LogOutViewRoute
import optimologic.driver.auth.logInOut.LoginViewRoute
import optimologic.driver.core.domain.interfaces.GpsManager
import optimologic.driver.core.domain.interfaces.Logger
import optimologic.driver.core.domain.interfaces.NavigationEventHandler
import optimologic.driver.core.domain.interfaces.PermissionManager
import optimologic.driver.core.domain.interfaces.SessionManager
import optimologic.driver.core.domain.models.appHelpModels.INITIAL_BOOT_DELAY
import optimologic.driver.core.domain.models.appHelpModels.LogEventType
import optimologic.driver.core.domain.models.appHelpModels.QUIT_APP_WINDOW_DELAY
import optimologic.driver.core.domain.models.appHelpModels.TripType
import optimologic.driver.core.domain.models.appModels.Photo
import optimologic.driver.core.domain.models.dialogType.DialogType
import optimologic.driver.core.domain.models.navigationEventsTypes.LocalNavigationEvent
import optimologic.driver.core.domain.models.navigationEventsTypes.LoginProcessEvent
import optimologic.driver.core.domain.models.navigationEventsTypes.OrderNavigationEvent
import optimologic.driver.core.domain.models.navigationEventsTypes.TripNavigationEvent
import optimologic.driver.core.ui.about.AboutViewRoute
import optimologic.driver.core.ui.appDialog.StyledDialogViewRoute
import optimologic.driver.core.ui.archival.ArchivalViewRoute
import optimologic.driver.core.ui.gpsOverlay.GpsRequiredViewRoute
import optimologic.driver.core.ui.loadingView.LoadingType
import optimologic.driver.core.ui.loadingView.LoadingViewRoute
import optimologic.driver.core.ui.navigation.NavigationManager
import optimologic.driver.core.ui.navigation.ViewRoute
import optimologic.driver.core.ui.permissionViews.PermissionViewRoute
import optimologic.driver.core.ui.photos.PhotoPreviewViewRoute
import optimologic.driver.core.ui.syncComponents.ForceSyncDialogRoute
import optimologic.driver.localtrip.currentLocalTripView.CurrentLocalTripViewRoute
import optimologic.driver.localtrip.localOrderActions.DeliverLocalOrderFormRoute
import optimologic.driver.localtrip.localOrderActions.PickupLocalOrderFormRoute
import optimologic.driver.localtrip.localOrderInfo.LocalOrderDetailsViewRoute
import optimologic.driver.localtrip.localTripDetails.LocalTripDetailsViewRoute
import optimologic.driver.trip.currentTripView.CurrentTripViewRoute
import optimologic.driver.trip.incomingTripView.IncomingTripsViewRoute
import optimologic.driver.trip.orderDeliverance.DeliverOrderFormRoute
import optimologic.driver.trip.orderDetails.OrderDetailsAddedViewRoute
import optimologic.driver.trip.tripActionViews.RejectTripViewRoute
import optimologic.driver.trip.tripActionViews.StartTripFormRoute
import optimologic.driver.trip.tripDetails.TripDetailsViewRoute
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NavigationManagerImpl
    @Inject
    constructor(
        private val sessionManager: SessionManager,
        private val gpsManager: GpsManager,
        private val permissionManager: PermissionManager,
        private val logger: Logger,
        private val appPreferences: SharedPreferences,
        @param:ApplicationContext private val appContext: Context,
    ) : NavigationManager,
        NavigationEventHandler {
        private var navController: MutableStateFlow<NavHostController?> = MutableStateFlow(null)
        private val scope = CoroutineScope(Dispatchers.IO)
        private val navigationScope = CoroutineScope(Dispatchers.Default)
        private val backedToQuitJob = mutableStateOf<Job?>(null)

        @OptIn(ExperimentalCoroutinesApi::class)
        private val currentDestination =
            navController
                .flatMapLatest {
                    it?.currentBackStackEntryFlow ?: flowOf(null)
                }.mapLatest {
                    it?.let {
                        ViewRoutesRegistry.getObjectForDestination(it, logger)
                    }
                }.stateIn(
                    scope,
                    SharingStarted.Eagerly,
                    null,
                )

        // TODO dodać ewentualną opcję zapisu ostatniego wyboru wyświetlanego rodzaju Tripa
        private val _tripTypeShown: MutableState<TripType> = mutableStateOf(getLastTripType() ?: TripType.TRIP)

        override val tripTypeShown: MutableState<TripType>
            get() = _tripTypeShown

        override fun changeTripType() {
            when (_tripTypeShown.value) {
                TripType.TRIP -> {
                    _tripTypeShown.value = TripType.LOCAL_TRIP
                    navigateTo(CurrentLocalTripViewRoute, NavType.ClearFullBackStack)
                }
                TripType.LOCAL_TRIP -> {
                    _tripTypeShown.value = TripType.TRIP
                    navigateTo(CurrentTripViewRoute, NavType.ClearFullBackStack)
                }
            }
            saveLastTripType(_tripTypeShown.value)
        }

        private fun saveLastTripType(type: TripType) {
            appPreferences.edit {
                putString("last_chosen_TripType", type.toString())
                apply()
            }
        }

        private fun getLastTripType(): TripType? = TripType.fromString(appPreferences.getString("last_chosen_TripType", null))

        override fun getCurrentDestination(): StateFlow<ViewRoute?> = currentDestination

        override fun getStartingView(): ViewRoute {
            val currentDestination =
                currentDestination.value.takeIf {
                    (
                        ViewRoutesRegistry.homeViews.containsRoute(currentDestination.value) &&
                            currentDestination.value != null
                    )
                }
            return currentDestination ?: if (sessionManager.loggedUserSessionData.value?.isLoggedIn() == true) {
                when (_tripTypeShown.value) {
                    TripType.TRIP -> CurrentTripViewRoute
                    TripType.LOCAL_TRIP -> CurrentLocalTripViewRoute
                }
            } else {
                LoginViewRoute
            }
        }

        private var gpsTrackingJob: Job? = null

        init {
            scope.launch {
                // wait for setting up navigation << MANDATORY BLOCK DON'T DELETE
                while (navController.value?.currentDestination == null) {
                    delay(INITIAL_BOOT_DELAY)
                }
                registerPermissionsObservation()
                while (sessionManager.loggedUserSessionData.value == null) {
                    delay(INITIAL_BOOT_DELAY)
                }
                if (sessionManager.loggedUserSessionData.value?.isLoggedIn() == true) {
                    while (currentDestination.value == PermissionViewRoute) {
                        delay(INITIAL_BOOT_DELAY)
                    }
                    handleLoginProcessNavigation(LoginProcessEvent.FinishedLoginProcess)
                }
                logger.handleEvent(
                    message = "Init ended",
                    type = LogEventType.Info,
                )
            }
            ViewRoutesRegistry.evaluateViewRoutes(logger)
        }

        private fun registerPermissionsObservation() {
            scope.launch {
                permissionManager.necessaryPermissionsState.collect {
                    if (it) { // zgodzono na wszystko
                        if (currentDestination.value == PermissionViewRoute) {
                            if (!navigateBack()) {
                                navigateTo(LoginViewRoute, NavType.ClearFullBackStack)
                            }
                        }
                    } else { // NIE - ma zgody na wszystko
                        navigateTo(PermissionViewRoute)
                    }
                }
            }
        }

        override fun setController(navController: NavHostController) {
            scope.launch {
                logger.handleEvent(
                    message = "Setting new navController",
                    type = LogEventType.Info,
                )
                this@NavigationManagerImpl.navController.emit(navController)
            }
        }

        private fun navigateTo(
            destination: ViewRoute,
            navType: NavType = NavType.None,
        ) {
            require(ViewRoutesRegistry.containsRoute(destination))

            if (currentDestination.value == destination) {
                return
            }
            val navOption = navType.navOption(destination)
            CoroutineScope(Dispatchers.Main).launch {
                // navController?.navigate(destination.route, navOptions)
                try {
                    navController.value?.navigate(destination.createRoute(), navOption)
                } catch (e: Exception) {
                    logger.handleEvent(
                        "Failed to navigate. Error:${e.message ?: e}",
                        LogEventType.Error,
                    )
                }
            }
        }

        private fun registerGpsObservationJob() =
            scope.launch {
                gpsManager.gpsStatus.collect { isGpsProviderAvailable ->
                    if (isGpsProviderAvailable) {
                        if (currentDestination.value == GpsRequiredViewRoute) {
                            logger.handleEvent(
                                message = "Missing gps - navigating to overlay",
                                type = LogEventType.Verbose,
                            )
                            if (!navigateBack()) {
                                navigateTo(IncomingTripsViewRoute, NavType.ClearFullBackStack)
                            }
                        }
                    } else {
                        logger.handleEvent(
                            message = "Missing gps - navigating to overlay",
                            type = LogEventType.Verbose,
                        )
                        navigateTo(GpsRequiredViewRoute)
                    }
                }
            }

        private suspend fun navigateBack(): Boolean =
            withContext(Dispatchers.Main) {
                var successfullyBacked = false
                navController.value?.let {
                    try {
                        ViewRoutesRegistry.getObjectForDestination(it.previousBackStackEntry!!, logger)
                        successfullyBacked = it.popBackStack()
                    } catch (_: Exception) {
                        backOnLastViewInStack()
                        successfullyBacked = true
                    }
                } ?: run {
                    logger.handleEvent(
                        "Missing navController",
                        LogEventType.Error,
                    )
                }
                return@withContext successfullyBacked
            }

        private fun backOnLastViewInStack() {
            if (backedToQuitJob.value?.isActive == true) {
                val homeIntent =
                    Intent(Intent.ACTION_MAIN).apply {
                        addCategory(Intent.CATEGORY_HOME)
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                appContext.startActivity(homeIntent)
            } else {
                backedToQuitJob.value =
                    scope.launch(Dispatchers.Default) {
                        delay(QUIT_APP_WINDOW_DELAY)
                        backedToQuitJob.value = null
                    }
            }
        }

        override fun backAction() {
            navigationScope.launch {
                logger.handleEvent(
                    message = "Back action invoke",
                    type = LogEventType.Verbose,
                )
                if (ViewRoutesRegistry.blockBackActionViews.containsRoute(currentDestination.value)) {
                    logger.handleEvent(
                        message = "No backing on ${currentDestination.value} viewRoute",
                        type = LogEventType.Warning,
                    )
                    return@launch
                }
                if (!navigateBack()) {
                    logger.handleEvent(
                        message = "Failed to perform back action on ${currentDestination.value} viewRoute",
                        type = LogEventType.Error,
                    )
                }
            }
        }

        override fun handleLoginProcessNavigation(loginProcessEvent: LoginProcessEvent) {
            when (loginProcessEvent) {
                LoginProcessEvent.ResignLoginProcess ->
                    navigateTo(
                        LoginViewRoute,
                        NavType.ClearFullBackStack,
                    )

                LoginProcessEvent.StartedSendingToken -> {
                    val dest =
                        LoadingViewRoute(
                            "Logging-in",
                            "Synchronizing login data, those actions require internet connection",
                            LoadingType.GREEN,
                        )
                    navigateTo(dest, NavType.ClearTillGivenView)
                }

                LoginProcessEvent.FailedSendingToken -> navigateTo(FailedSendingTokenViewRoute)

                LoginProcessEvent.FinishedLoginProcess ->
                    navigationScope.launch {
                        val firstAfterLoginDestination =
                            when (_tripTypeShown.value) {
                                TripType.TRIP -> CurrentTripViewRoute
                                TripType.LOCAL_TRIP -> CurrentLocalTripViewRoute
                            }
                        navigateTo(
                            firstAfterLoginDestination,
                            NavType.ClearFullBackStack,
                        )
                        if (gpsTrackingJob?.isActive == true) {
                            gpsTrackingJob?.cancel()
                        }
                        gpsTrackingJob = registerGpsObservationJob()
                    }

                LoginProcessEvent.LogOutWithSuccess -> {
                    navigateTo(LoginViewRoute, NavType.ClearFullBackStack)
                    gpsTrackingJob?.cancel()
                    gpsTrackingJob = null
                }

                LoginProcessEvent.ShowLogOutDialog -> navigateTo(LogOutViewRoute)
                LoginProcessEvent.FailedLogout -> { // HYMMM NO I CO JA CI MAM KURWA NA TO PORADZIĆ ?
                }
            }
        }

        override fun handleShowSyncEvent(dismissAction: Boolean) {
            scope.launch {
                if (dismissAction) {
                    navigateBack()
                } else {
                    navigateTo(ForceSyncDialogRoute)
                }
            }
        }

        override fun handleTripNavigationEvent(tripNavEvent: TripNavigationEvent) =
            when (tripNavEvent) {
                TripNavigationEvent.NavigateFloatingActionButton -> {
                    val dest =
                        if (currentDestination.value in ViewRoutesRegistry.fabCurrentViews) {
                            IncomingTripsViewRoute
                        } else {
                            CurrentTripViewRoute
                        }
                    navigateTo(dest, NavType.ClearFullBackStack)
                }
                is TripNavigationEvent.OpenStartTripSheet -> navigateTo(StartTripFormRoute(tripNavEvent.tripId))
                is TripNavigationEvent.RejectTripForm -> navigateTo(RejectTripViewRoute(tripNavEvent.tripId))
                is TripNavigationEvent.ShowTripDetails ->
                    navigateTo(TripDetailsViewRoute(tripNavEvent.tripId))
                is TripNavigationEvent.HideStartTripForm -> {
                    navigateTo(
                        IncomingTripsViewRoute,
                        NavType.ClearTillGivenView,
                    )
                }
                is TripNavigationEvent.FailedToStartTrip ->
                    scope.launch {
                        if (currentDestination.value is LoadingViewRoute) {
                            navigateBack()
                        }
                    }
                is TripNavigationEvent.SucceedToStartTrip -> navigateTo(CurrentTripViewRoute, navType = NavType.ClearFullBackStack)
            }

        override fun handleTripArchivalAction() {
            navigateTo(ArchivalViewRoute)
        }

        override fun handleOrderNavigationEvent(orderNavEvent: OrderNavigationEvent) {
            when (orderNavEvent) {
                is OrderNavigationEvent.ShowOrderAddedDetails -> navigateTo(OrderDetailsAddedViewRoute(orderNavEvent.orderIdentifier))
                is OrderNavigationEvent.StartDeliveringOrder -> navigateTo(DeliverOrderFormRoute(orderNavEvent.orderIdentifier))
            }
        }

        override fun handleShowSimpleDialog(
            title: String,
            buttonText: String,
            dialogType: DialogType,
        ) {
            navigateTo(
                StyledDialogViewRoute(
                    mainText = title.replace("/", "|"),
                    buttonText = buttonText,
                    type = dialogType,
                ),
            )
        }

        override fun handleShowPhotoPreview(photo: Photo) {
            navigateTo(
                PhotoPreviewViewRoute(
                    photo.id,
                    photo.url,
                    photo.webUrl,
                ),
            )
        }

        override fun handleShowAbout() {
            navigateTo(AboutViewRoute)
        }

        override fun handleLocalNavigationEvent(localNavigationEvent: LocalNavigationEvent) {
            when (localNavigationEvent) {
                is LocalNavigationEvent.LocalOrderDetails ->
                    navigateTo(
                        LocalOrderDetailsViewRoute(
                            localNavigationEvent.orderIdentifier,
                        ),
                    )
                is LocalNavigationEvent.ShowLocalTripDetails ->
                    navigateTo(
                        LocalTripDetailsViewRoute(
                            localNavigationEvent.localTripId,
                        ),
                    )
                is LocalNavigationEvent.PickupLocalOrder ->
                    navigateTo(
                        PickupLocalOrderFormRoute(
                            localNavigationEvent.orderIdentifier,
                        ),
                    )
                is LocalNavigationEvent.DeliverLocalOrder ->
                    navigateTo(
                        DeliverLocalOrderFormRoute(
                            localNavigationEvent.orderIdentifier,
                        ),
                    )
            }
        }
    }
