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
import com.bookifyapp.presentation.group.GroupsScreen
import com.bookifyapp.presentation.group.ChatScreen
import com.bookifyapp.presentation.group.GroupInfoScreen
import com.bookifyapp.presentation.group.GroupRequestsScreen
import com.bookifyapp.presentation.group.SearchGroupsScreen
import com.bookifyapp.presentation.main.profile.summary.BookSummaryScreen
import com.bookifyapp.presentation.public_profile.PublicProfileScreen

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

        // --- ZONA GRUPURI

        // 1. Modific GroupsScreen call sa aiba onSearchClick si onRequestsClick
        composable(route = BottomBarItem.Groups.route){
            GroupsScreen(
                onGroupClick = { groupId, adminId ->
                    bottomNavController.navigate(Screen.Chat.createRoute(groupId, adminId))
                },
                onSearchClick = {
                    bottomNavController.navigate(Screen.SearchGroups.route)
                },
                onRequestsClick = { groupId ->
                    bottomNavController.navigate(Screen.GroupRequests.createRoute(groupId))
                }
            )
        }


        // 1A. Adauga noul ecran
        composable(route = Screen.SearchGroups.route) {
            SearchGroupsScreen(
                onBack = { bottomNavController.popBackStack() }
            )
        }

        //1.B
        composable(
            route = Screen.GroupRequests.route,
            arguments = listOf(navArgument("groupId") { type = NavType.IntType })
        ) { entry ->
            val groupId = entry.arguments?.getInt("groupId") ?: return@composable
            GroupRequestsScreen(
                groupId = groupId,
                onBack = { bottomNavController.popBackStack() }
            )
        }

        // 2. Ecranul de Chat (Ascuns, accesibil doar din lista)
        composable(
            route = Screen.Chat.route,
            arguments = listOf(
                navArgument("groupId") { type = NavType.IntType },
                navArgument("adminId") { type = NavType.IntType }
            )
        ) { entry ->
            val groupId = entry.arguments?.getInt("groupId") ?: 0
            val adminId = entry.arguments?.getInt("adminId") ?: 0

            ChatScreen(
                groupId = groupId,
                adminId = adminId,
                onBack = { bottomNavController.popBackStack() },
                onInfoClick = { gId, aId ->
                    // Navigam spre Info
                    bottomNavController.navigate(Screen.GroupInfo.createRoute(gId, aId))
                }
            )
        }


        //GROUP INFO SCREEN
        composable(
            route = Screen.GroupInfo.route,
            arguments = listOf(
                navArgument("groupId") { type = NavType.IntType },
                navArgument("adminId") { type = NavType.IntType }
            )
        ) { entry ->
            val groupId = entry.arguments?.getInt("groupId") ?: 0
            val adminId = entry.arguments?.getInt("adminId") ?: 0

            GroupInfoScreen(
                groupId = groupId,
                adminId = adminId,
                onBack = { bottomNavController.popBackStack() },
                onMemberClick = { userId ->
                    bottomNavController.navigate(Screen.PublicProfile.createRoute(userId))
                },
                onLeftGroup = {
                    //bottomNavController.popBackStack(BottomBarItem.Groups.route, inclusive = false)
                    //bottomNavController.popBackStack()
                    bottomNavController.navigate(BottomBarItem.Groups.route) {
                        popUpTo(Graph.MAIN) { inclusive = false }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }

        // --------------------------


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

        composable(
            route = Screen.BookSummary.route,
            arguments = listOf(navArgument("bookId") { type = NavType.IntType })
        ) { entry ->
            val bookId = entry.arguments?.getInt("bookId") ?: return@composable

            BookSummaryScreen(
                navController = bottomNavController,
                bookId = bookId
            )
        }


        composable(
            route = Screen.PublicProfile.route,
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) { entry ->
            val userId = entry.arguments?.getInt("userId") ?: return@composable
            val currentUserId = profileViewModel.sqlUserId ?: return@composable

            PublicProfileScreen(
                userId = userId,
                currentUserId = currentUserId,
                onBack = { bottomNavController.popBackStack() }
            )
        }

    }
}