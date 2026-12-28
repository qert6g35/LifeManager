package optimologic.driver.navComponents.navOrchestration

import androidx.navigation.NavOptions
import optimologic.driver.core.ui.navigation.ViewRoute

enum class NavType(
    val navOption: (ViewRoute) -> NavOptions?,
) {
    ClearFullBackStack({
        NavOptions
            .Builder()
            .setPopUpTo(0, inclusive = true)
            .setLaunchSingleTop(true)
            .build()
    }),
    ClearTillGivenView({
        NavOptions
            .Builder()
            .setPopUpTo(it.createRoute(), inclusive = true)
            .setLaunchSingleTop(true)
            .build()
    }),
    None({ null }),
}
