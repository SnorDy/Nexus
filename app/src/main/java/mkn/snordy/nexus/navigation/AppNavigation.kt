package mkn.snordy.nexus.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.compose.rememberNavController
import mkn.snordy.nexus.ui.AuthScreen
import mkn.snordy.nexus.ui.NexusMainScreen
import mkn.snordy.nexus.ui.notescreen.NoteScreen

sealed class Screen(val route: String) {

    data object Main : Screen("main")
    data object Auth : Screen("auth")
    data object Note : Screen("note")
}

@Composable
fun AppNavigation(
    modifier: Modifier,
    notificationRoute: String? = null,
    onNotificationRouteHandled: () -> Unit = {}
) {
    val navController = rememberNavController()

    LaunchedEffect(notificationRoute) {
        notificationRoute?.let { route ->
            navController.navigate(route) {
                launchSingleTop = true
            }
            onNotificationRouteHandled()
        }
    }

    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = Screen.Main.route
    ) {
        composable(Screen.Main.route) {
            NexusMainScreen(onNavigateToAuth = {
                navController.navigate(
                    Screen.Auth.route
                )
            }, onNavigateToNote = { navController.navigate(Screen.Note.route) })
        }
        dialog(Screen.Auth.route) { AuthScreen(onBack = { navController.popBackStack() }) }
        composable(Screen.Note.route) { NoteScreen(onBack = { navController.popBackStack() }) }
    }


}