package id.antasari.p5datasave_230104040214.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import id.antasari.p5datasave_230104040214.ui.screens.AboutScreen
import id.antasari.p5datasave_230104040214.ui.screens.FilesScreen
import id.antasari.p5datasave_230104040214.ui.screens.HomeScreen
import id.antasari.p5datasave_230104040214.ui.screens.SharedPrefsScreen

@Composable
fun NavGraph(
    navController: NavHostController,
    onDarkModeChange: (Boolean) -> Unit = {},
    startDestination: String = Destination.Home.route
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Destination.Home.route) {
            HomeScreen(
                onNavigateToSP = { navController.navigate(Destination.SharedPrefs.route) },
                onNavigateToFiles = { navController.navigate(Destination.Files.route) }
            )
        }
        composable(Destination.SharedPrefs.route) {
            SharedPrefsScreen(
                onDarkModeChange = onDarkModeChange
            )
        }
        composable(Destination.Files.route) {
            FilesScreen()
        }
        composable(Destination.About.route) {
            AboutScreen()
        }
    }
}