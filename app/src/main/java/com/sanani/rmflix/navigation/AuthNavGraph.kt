package com.sanani.rmflix.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sanani.rmflix.presentation.screen.login.LoginScreen
import com.sanani.rmflix.presentation.screen.registration.RegistrationScreen

@Composable
fun AuthNavGraph(
    hasAccount: Boolean,
    onSignedIn: () -> Unit,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = if (hasAccount) LoginRoute else RegistrationRoute,
        modifier = modifier,
    ) {
        composable<RegistrationRoute> {
            RegistrationScreen(
                onRegistered = {
                    // after registering only the login screen stays in the stack
                    navController.navigate(LoginRoute) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                },
            )
        }
        composable<LoginRoute> {
            LoginScreen(
                onSignedIn = onSignedIn,
                onCreateAccount = { navController.navigate(RegistrationRoute) { launchSingleTop = true } },
            )
        }
    }
}
