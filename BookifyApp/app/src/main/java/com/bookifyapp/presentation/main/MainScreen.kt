package com.bookifyapp.presentation.main

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import com.bookifyapp.presentation.navigation.MainNavGraph
import com.bookifyapp.presentation.navigation.bottomBar.BottomNavBar

@Composable
fun MainScreen(
    rootNavController: NavHostController,
    bottomNavController: NavHostController = rememberNavController()
){

    Scaffold(
        bottomBar = { BottomNavBar(navController = bottomNavController) }
    ){innerPadding ->

        Column(modifier = Modifier.padding(innerPadding)) {
            MainNavGraph(
                rootNavController = rootNavController,
                bottomNavController = bottomNavController
            )
        }
    }
}