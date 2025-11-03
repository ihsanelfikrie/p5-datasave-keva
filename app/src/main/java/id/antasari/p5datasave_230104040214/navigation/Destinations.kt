package id.antasari.p5datasave_230104040214.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Destination(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Home : Destination("home", "Home", Icons.Default.Home)
    object SharedPrefs : Destination("sp", "SharedPrefs", Icons.Default.Settings)
    object Files : Destination("files", "Files", Icons.Default.Description)
    object About : Destination("about", "About", Icons.Default.Info)
}

val bottomNavItems = listOf(
    Destination.Home,
    Destination.SharedPrefs,
    Destination.Files,
    Destination.About
)