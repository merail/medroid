package merail.tools.widget

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable
data object WidgetsRoute

fun NavController.navigateToWidgets(
    navOptions: NavOptionsBuilder.() -> Unit = {},
) {
    navigate(
        route = WidgetsRoute,
        builder = {
            launchSingleTop = true
            navOptions()
        },
    )
}

fun NavGraphBuilder.widgetsScreen(
    onBack: () -> Unit,
) {
    composable<WidgetsRoute> {
        WidgetsScreen(onBack = onBack)
    }
}
