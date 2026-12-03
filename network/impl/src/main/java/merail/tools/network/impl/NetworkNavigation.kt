package merail.tools.network.impl

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable
data object NetworkRoute

fun NavController.navigateToNetwork(
    navOptions: NavOptionsBuilder.() -> Unit = {},
) {
    navigate(
        route = NetworkRoute,
        builder = {
            launchSingleTop = true
            navOptions()
        },
    )
}

fun NavGraphBuilder.networkScreen(
    onBack: () -> Unit,
) {
    composable<NetworkRoute> {
        NetworkScreen(onBack = onBack)
    }
}
