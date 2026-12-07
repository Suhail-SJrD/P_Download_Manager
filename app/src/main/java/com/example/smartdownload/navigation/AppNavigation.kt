package com.example.smartdownload.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.Navigation
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.smartdownload.screen.Download.DownloadScreen
import com.example.smartdownload.screen.History.DownloadHistory

sealed class NavigationRoutes(val route: String) {
    object DownloadHistory : NavigationRoutes("download_history")
    object DownloadScreen : NavigationRoutes("download_screen")
}

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = NavigationRoutes.DownloadHistory.route,
        modifier = Modifier.fillMaxSize()
    ) {

        composable(NavigationRoutes.DownloadHistory.route) {
            DownloadHistory(navController)
        }

        composable(NavigationRoutes.DownloadScreen.route) {
            DownloadScreen(navController)
        }

    }


}