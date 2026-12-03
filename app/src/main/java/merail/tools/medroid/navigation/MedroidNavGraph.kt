package merail.tools.medroid.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import merail.tools.devtoolbox.impl.devToolboxScreen
import merail.tools.devtoolbox.impl.navigateToDevToolbox
import merail.tools.home.HomeRoute
import merail.tools.home.homeScreen
import merail.tools.info.impl.infoScreen
import merail.tools.info.impl.navigateToInfo
import merail.tools.network.impl.navigateToNetwork
import merail.tools.network.impl.networkScreen
import merail.tools.packages.impl.appDetailsScreen
import merail.tools.packages.impl.navigateToAppDetails
import merail.tools.packages.impl.navigateToPackages
import merail.tools.packages.impl.packagesScreen

@Composable
fun MedroidNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier,
    ) {
        homeScreen(
            navigateToInfo = navController::navigateToInfo,
            navigateToPackages = navController::navigateToPackages,
            navigateToDevToolbox = navController::navigateToDevToolbox,
            navigateToNetwork = navController::navigateToNetwork,
        )

        infoScreen(onBack = navController::navigateUp)

        packagesScreen(
            onBack = navController::navigateUp,
            onAppClick = { packageName ->
                navController.navigateToAppDetails(packageName)
            },
        )

        appDetailsScreen(onBack = navController::navigateUp)

        devToolboxScreen(onBack = navController::navigateUp)

        networkScreen(onBack = navController::navigateUp)
    }
}
