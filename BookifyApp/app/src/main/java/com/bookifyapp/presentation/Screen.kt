package com.bookifyapp.presentation

sealed class Screen(val route: String) {
    object Login: Screen("login_screen")
    object Register: Screen("register_screen")
    object Home: Screen("home_screen")
    object Settings: Screen("settings_screen")
    object Profile: Screen("profile_screen")
    object BookSearch: Screen("book_search_screen")
    object BookDetails: Screen("book_screen")

    //object ForgotPasswordScreen: Screen("forgot_password_screen")
}