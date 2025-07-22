package com.cadastro.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.cadastro.app.data.Screen
import com.cadastro.app.data.RegistrationViewModel
import com.cadastro.app.ui.*

@Composable
fun AppNavigation(navController: NavHostController, viewModel: RegistrationViewModel) {
    NavHost(navController = navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) {
            HomeScreen(navController = navController)
        }
        composable(Screen.NewRegistration.route) {
            NewRegistrationScreen(navController = navController, viewModel = viewModel)
        }
        composable(Screen.List.route) {
            ListScreen(navController = navController, viewModel = viewModel)
        }
        composable(Screen.RegistrationDetail.route) { backStackEntry ->
            val registrationId = backStackEntry.arguments?.getString("registrationId")
            registrationId?.let {
                RegistrationDetailScreen(navController = navController, viewModel = viewModel, registrationId = it)
            }
        }
        composable(Screen.EditRegistration.route) { backStackEntry ->
            val registrationId = backStackEntry.arguments?.getString("registrationId")
            registrationId?.let {
                EditRegistrationScreen(navController = navController, viewModel = viewModel, registrationId = it)
            }
        }
    }
}