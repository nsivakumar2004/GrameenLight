package com.grameenlight.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.grameenlight.app.ui.screens.EnergyScreen
import com.grameenlight.app.ui.screens.PoleMapScreen
import com.grameenlight.app.ui.screens.TrackerScreen
import com.grameenlight.app.viewmodel.PoleViewModel

/**
 * Root navigation host — wires routes to composable screens.
 */
@Composable
fun AppNavHost(
    navController: NavHostController,
    viewModel: PoleViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.PoleMap.route
    ) {
        composable(Screen.PoleMap.route) {
            PoleMapScreen(viewModel = viewModel)
        }
        composable(Screen.Tracker.route) {
            TrackerScreen(viewModel = viewModel)
        }
        composable(Screen.Energy.route) {
            EnergyScreen(viewModel = viewModel)
        }
    }
}
