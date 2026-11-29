package merail.tools.devtoolbox.impl

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable
data object DevToolboxRoute

fun NavController.navigateToDevToolbox(
    navOptions: NavOptionsBuilder.() -> Unit = {},
) {
    navigate(
        route = DevToolboxRoute,
        builder = {
            launchSingleTop = true
            navOptions()
        },
    )
}

fun NavGraphBuilder.devToolboxScreen(
    onBack: () -> Unit,
) {
    composable<DevToolboxRoute> {
        DevToolboxScreen(onBack = onBack)
    }
}
