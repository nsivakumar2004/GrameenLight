package com.grameenlight.app.navigation

/**
 * Sealed class holding all navigation route constants.
 */
sealed class Screen(val route: String) {
    object PoleMap   : Screen("pole_map")
    object Tracker   : Screen("tracker")
    object Energy    : Screen("energy")
}
