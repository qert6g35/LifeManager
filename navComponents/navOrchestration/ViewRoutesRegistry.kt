package optimologic.driver.navComponents.navOrchestration

import androidx.navigation.NavBackStackEntry
import optimologic.driver.auth.AuthViewAggregator
import optimologic.driver.auth.failedSendingToken.FailedSendingTokenViewRoute
import optimologic.driver.auth.logInOut.LogOutViewRoute
import optimologic.driver.auth.logInOut.LoginViewRoute
import optimologic.driver.core.domain.interfaces.Logger
import optimologic.driver.core.domain.models.appHelpModels.LogEventType
import optimologic.driver.core.ui.about.AboutViewRoute
import optimologic.driver.core.ui.appDialog.StyledDialogViewRoute
import optimologic.driver.core.ui.archival.ArchivalViewRoute
import optimologic.driver.core.ui.gpsOverlay.GpsRequiredViewRoute
import optimologic.driver.core.ui.loadingView.LoadingViewRoute
import optimologic.driver.core.ui.navigation.CoreUiViewAggregator
import optimologic.driver.core.ui.navigation.ViewRoute
import optimologic.driver.core.ui.permissionViews.PermissionViewRoute
import optimologic.driver.core.ui.syncComponents.ForceSyncDialogRoute
import optimologic.driver.localtrip.LocalTripViewAggregator
import optimologic.driver.localtrip.currentLocalTripView.CurrentLocalTripViewRoute
import optimologic.driver.localtrip.localOrderActions.DeliverLocalOrderFormRoute
import optimologic.driver.localtrip.localOrderActions.PickupLocalOrderFormRoute
import optimologic.driver.localtrip.localOrderInfo.LocalOrderDetailsViewRoute
import optimologic.driver.localtrip.localTripDetails.LocalTripDetailsViewRoute
import optimologic.driver.trip.TripViewAggregator
import optimologic.driver.trip.currentTripView.CurrentTripViewRoute
import optimologic.driver.trip.incomingTripView.IncomingTripsViewRoute
import optimologic.driver.trip.orderDeliverance.DeliverOrderFormRoute
import optimologic.driver.trip.orderDetails.OrderDetailsAddedViewRoute
import optimologic.driver.trip.tripActionViews.RejectTripViewRoute
import optimologic.driver.trip.tripActionViews.StartTripFormRoute
import optimologic.driver.trip.tripDetails.TripDetailsViewRoute

object ViewRoutesRegistry {
    private val routes: List<ViewRoute> =
        AuthViewAggregator.getAllViewRoutes + // Auth related ViewRoute
            TripViewAggregator.getAllViewRoutes + // Trip related ViewRoutes
            LocalTripViewAggregator.getAllViewRoutes + // LocalTrip related ViewRoutes
            CoreUiViewAggregator.getAllViewRoutes // Other/CoreUi

    fun evaluateViewRoutes(logger: Logger) {
        for (i in 0..routes.size - 2) {
            for (j in i + 1..routes.size - 1) {
                if (routes[i].route == routes[j].route) {
                    logger.handleCriticalError(
                        "Route:${routes[i]} and Route:${routes[j]} have the same ITEM.route",
                    )
                }
            }
        }
    }

    fun containsRoute(route: ViewRoute): Boolean = routes.any { it.route == route.route }

    fun getObjectForDestination(
        route: NavBackStackEntry,
        logger: Logger,
    ): ViewRoute {
        routes.forEach {
            it.formEntry(route)?.let { route ->
                logger.handleEvent(
                    "currentDestination changed $route",
                    type = LogEventType.Verbose,
                )
                return route
            }
        }
        throw IllegalArgumentException("No route found for $route")
    }

    val blockBackActionViews: List<ViewRoute> get() =
        listOf(
            PermissionViewRoute,
            LoadingViewRoute(),
            LoginViewRoute,
            FailedSendingTokenViewRoute,
            GpsRequiredViewRoute,
            ForceSyncDialogRoute,
        )

    val topBarBackActionViews: List<ViewRoute> get() =
        listOf(
            RejectTripViewRoute(),
            DeliverOrderFormRoute(),
            DeliverLocalOrderFormRoute(),
            PickupLocalOrderFormRoute(),
            TripDetailsViewRoute(),
            LocalTripDetailsViewRoute(),
            LocalOrderDetailsViewRoute(),
            OrderDetailsAddedViewRoute(),
            ArchivalViewRoute,
            AboutViewRoute,
        )

    val routsWithoutTopBar: List<ViewRoute> get() =
        listOf(
            StartTripFormRoute(),
            PermissionViewRoute,
            LoadingViewRoute(),
            LoginViewRoute,
            FailedSendingTokenViewRoute,
            GpsRequiredViewRoute,
            StyledDialogViewRoute(),
        )

    val routsWithFab: List<ViewRoute> get() =
        listOf(
            IncomingTripsViewRoute,
        ) + fabCurrentViews

    val fabCurrentViews: List<ViewRoute> get() =
        listOf(
            CurrentTripViewRoute,
        )

    val hideSyncButtonViews: List<ViewRoute> get() =
        listOf(
            // Auth Module
            LoginViewRoute,
            LogOutViewRoute,
            FailedSendingTokenViewRoute,
            LoadingViewRoute(),
            PermissionViewRoute,
            ForceSyncDialogRoute,
            StyledDialogViewRoute(),
        )

    val homeViews: List<ViewRoute> get() =
        listOf(
            CurrentTripViewRoute,
            IncomingTripsViewRoute,
            CurrentLocalTripViewRoute,
        )
}

fun List<ViewRoute>.containsRoute(x: ViewRoute?): Boolean {
    this.forEach {
        if (it.route == x?.route) {
            return true
        }
    }
    return false
}
