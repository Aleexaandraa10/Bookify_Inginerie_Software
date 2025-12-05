package com.bookifyapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.bookifyapp.presentation.Screen
import com.bookifyapp.presentation.main.HomeScreen
import com.bookifyapp.presentation.main.SettingsScreen
import com.bookifyapp.presentation.main.profile.ProfileScreen
import com.bookifyapp.presentation.main.profile.ProfileViewModel
import com.bookifyapp.presentation.main.profile.addBook.BookAddingViewModel
import com.bookifyapp.presentation.main.profile.addBook.BookSearchScreen
import com.bookifyapp.presentation.main.profile.detailsBook.BookDetailsScreen
import com.bookifyapp.presentation.main.profile.edit.EditProfileScreen
import com.bookifyapp.presentation.navigation.bottomBar.BottomBarItem
import com.google.firebase.auth.FirebaseAuth
import com.bookifyapp.presentation.main.profile.removeBook.BookRemovingScreen
import com.bookifyapp.presentation.main.profile.removeBook.BookRemovingViewModel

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
        composable(route = BottomBarItem.Profile.route) {

            // De fiecare dată când intrăm pe Profile → Reîncarcă lista din server
            LaunchedEffect(Unit) {
                profileViewModel.refreshBooks()
            }
            ProfileScreen(
                navController = bottomNavController,
                viewModel = profileViewModel
            )
        }

        composable(Screen.EditProfile.route) {
            EditProfileScreen(
                navController = bottomNavController,
                viewModel = hiltViewModel(),
                profileViewModel = profileViewModel   // ← trimitem același VM
            )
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

        composable(
            route = Screen.BookRemove.route,
            arguments = listOf(navArgument("bookId") { type = NavType.IntType })
        ) { entry ->
            val bookId = entry.arguments?.getInt("bookId") ?: 0
            val bookRemovingVM: BookRemovingViewModel = hiltViewModel()

            BookRemovingScreen(
                navController = bottomNavController,
                viewModel = bookRemovingVM,
                bookId = bookId
            )
        }

        composable(
            route = Screen.BookDetails.route,
            arguments = listOf(navArgument("book_id") { type = NavType.IntType })
        ){

            BookDetailsScreen(
                navController = bottomNavController,
            )
        }

    }
}