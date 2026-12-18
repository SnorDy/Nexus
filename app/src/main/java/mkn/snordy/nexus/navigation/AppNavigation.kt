package mkn.snordy.nexus.navigation

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.compose.rememberNavController
import mkn.snordy.nexus.ui.AuthScreen
import mkn.snordy.nexus.ui.NexusMainScreen
import mkn.snordy.nexus.ui.functionscreen.FunctionsScreen
import mkn.snordy.nexus.ui.notescreen.NoteScreen
import mkn.snordy.nexus.viewModel.AuthViewModel

sealed class Screen(val route: String) {

    data object Main : Screen("main")
    data object Auth : Screen("auth")
    data object Note : Screen("note")
    data object Functions: Screen("functions")
}

@Composable
fun AppNavigation(
    modifier: Modifier,
    notificationRoute: String? = null,
    onNotificationRouteHandled: () -> Unit = {}
) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()

    LaunchedEffect(Unit) {
        authViewModel.checkSession()
    }

    LaunchedEffect(notificationRoute) {
        notificationRoute?.let { route ->
            navController.navigate(route) {
                launchSingleTop = true
            }
            onNotificationRouteHandled()
        }
    }
    val context = LocalContext.current

    NavHost(
        modifier = modifier,
        navController = navController,
        startDestination = Screen.Main.route
    ) {

        composable(Screen.Main.route) {
            NexusMainScreen(
                onNavigateToAuth = {
                    navController.navigate(
                        Screen.Auth.route
                    )
                },
                onNavigateToNote = { navController.navigate(Screen.Note.route) },
                onExit =  {(context as? Activity)?.finish()},
                authViewModel = authViewModel,
                onNavigateToFunctions = {navController.navigate(Screen.Functions.route)}
            )
        }
        dialog(Screen.Auth.route) {
            AuthScreen(
                onBack = { navController.popBackStack() },
                viewModel = authViewModel
            )
        }
        composable(Screen.Note.route) { NoteScreen(onBack = { navController.popBackStack() }) }
        composable(Screen.Functions.route) { FunctionsScreen(onBack = { navController.popBackStack() }) }
    }


}