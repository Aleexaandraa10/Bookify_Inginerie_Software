package com.bookifyapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.bookifyapp.presentation.Screen
import com.bookifyapp.presentation.main.HomeScreen
import com.bookifyapp.presentation.main.SettingsScreen
import com.bookifyapp.presentation.main.profile.ProfileScreen
import com.bookifyapp.presentation.main.profile.ProfileViewModel
import com.bookifyapp.presentation.main.profile.addBook.BookAddingViewModel
import com.bookifyapp.presentation.main.profile.addBook.BookSearchScreen
import com.bookifyapp.presentation.navigation.bottomBar.BottomBarItem
import com.google.firebase.auth.FirebaseAuth

@Composable
fun MainNavGraph(
    rootNavController: NavHostController,
    bottomNavController: NavHostController
){

    val profileViewModel: ProfileViewModel = hiltViewModel() // ViewModel specific Profile
    val bookAddingViewModel: BookAddingViewModel = hiltViewModel() // ViewModel specific BookSearch


    NavHost(
        navController = bottomNavController,
        route = Graph.MAIN,
        startDestination = BottomBarItem.Home.route
    ){
        composable(route = BottomBarItem.Home.route){
            HomeScreen()
        }

        composable(route = BottomBarItem.Profile.route){
            ProfileScreen(
                navController = bottomNavController,
                viewModel = profileViewModel)
        }

        composable(route = BottomBarItem.Settings.route){
            SettingsScreen(
                onLogout = {
                    FirebaseAuth.getInstance().signOut()
                    rootNavController.navigate(Graph.AUTH) {
                        popUpTo(Graph.MAIN) { inclusive = true }
                    }
                }
            )
        }

        composable(route = Screen.BookSearch.route){
            BookSearchScreen(
                navController = bottomNavController,
                profileViewModel = profileViewModel,
                bookAddingViewModel = bookAddingViewModel
            )
        }



//        composable(route = Screen.BookDetails.route){
//            //argument("")
//        }

    }
}