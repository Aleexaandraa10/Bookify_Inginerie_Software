package com.bookifyapp.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.bookifyapp.presentation.Screen
import com.bookifyapp.presentation.auth.LoginScreen
import com.bookifyapp.presentation.auth.RegisterScreen

fun NavGraphBuilder.authNavGraph(
    navController: NavHostController
){
    navigation(
        route = Graph.AUTH,
        startDestination = Screen.Login.route
    ){//Asta insemna ca atunci cand avem navController.navigate(Screen.Login.route)
        //mergem la ecranul de login
        composable(route = Screen.Login.route){
            LoginScreen(navController = navController)
        }

        composable(route = Screen.Register.route){
            RegisterScreen(navController = navController)
        }

    }
}