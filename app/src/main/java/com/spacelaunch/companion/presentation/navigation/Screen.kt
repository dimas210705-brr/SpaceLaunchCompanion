package com.spacelaunch.companion.presentation.navigation

sealed class Screen(val route: String) {
    data object Launches : Screen("launches")
    data object Favorites : Screen("favorites")
    data object Detail : Screen("detail/{launchId}") {
        fun createRoute(launchId: String) = "detail/$launchId"
    }
}
