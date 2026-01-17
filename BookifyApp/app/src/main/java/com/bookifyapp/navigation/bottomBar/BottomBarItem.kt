package com.bookifyapp.navigation.bottomBar


import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector
import com.bookifyapp.presentation.Screen


sealed class BottomBarItem(
    val route: String,
    val icon: ImageVector,
    val title: String
){
    object Home: BottomBarItem(
        route = Screen.Home.route,
        icon = Icons.Default.Home,
        title = "Home"
    )
    object Library: BottomBarItem(
        route = Screen.Library.route,
        icon = Icons.AutoMirrored.Filled.LibraryBooks,
        title = "Library"
    )
    object Profile: BottomBarItem(
        route = Screen.Profile.route,
        icon = Icons.Default.Person,
        title = "Profile"
    )
    object Settings: BottomBarItem(
        route = Screen.Settings.route,
        icon = Icons.Default.Settings,
        title = "Settings"
    )

    object Groups : BottomBarItem(
        route = "groups",
        icon = Icons.Default.Group,
        title = "Groups"
    )
}
