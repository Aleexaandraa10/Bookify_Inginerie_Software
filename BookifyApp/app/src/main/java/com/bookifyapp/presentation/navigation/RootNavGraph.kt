package com.bookifyapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.bookifyapp.presentation.main.MainScreen

@Composable
fun RootNavGraph(
    navController: NavHostController
){
    NavHost(
        navController = navController,
        startDestination = Graph.AUTH
    ){
        authNavGraph(navController = navController)

        composable(route = Graph.MAIN){
            MainScreen(
                rootNavController = navController
            )
        }
    }
}