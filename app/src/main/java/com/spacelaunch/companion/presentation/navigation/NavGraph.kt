package com.spacelaunch.companion.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.spacelaunch.companion.presentation.detail.DetailScreen
import com.spacelaunch.companion.presentation.detail.DetailViewModel
import com.spacelaunch.companion.presentation.favorites.FavoritesScreen
import com.spacelaunch.companion.presentation.favorites.FavoritesViewModel
import com.spacelaunch.companion.presentation.launches.LaunchesScreen
import com.spacelaunch.companion.presentation.launches.LaunchesViewModel

@Composable
fun NavGraph(navController: NavHostController, modifier: Modifier = Modifier) {
    NavHost(
        navController = navController,
        startDestination = Screen.Launches.route,
        modifier = modifier
    ) {
        composable(Screen.Launches.route) {
            val viewModel: LaunchesViewModel = hiltViewModel()
            LaunchesScreen(
                viewModel = viewModel,
                onLaunchClick = { launchId ->
                    navController.navigate(Screen.Detail.createRoute(launchId))
                }
            )
        }

        composable(Screen.Favorites.route) {
            val viewModel: FavoritesViewModel = hiltViewModel()
            FavoritesScreen(
                viewModel = viewModel,
                onLaunchClick = { launchId ->
                    navController.navigate(Screen.Detail.createRoute(launchId))
                }
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(
                navArgument("launchId") { type = NavType.StringType }
            )
        ) {
            val viewModel: DetailViewModel = hiltViewModel()
            DetailScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
