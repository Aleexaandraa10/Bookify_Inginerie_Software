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
//NOT REALLY, IS A MOBILE APPLICATION
    /* TODO: After implementing authentication
//    val token = "JSON Web Token"
//    val startDestination = if(token.isNotEmpty()) Graph.MAIN else Graph.AUTH
     */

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