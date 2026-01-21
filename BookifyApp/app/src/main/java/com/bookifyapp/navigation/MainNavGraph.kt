package com.bookifyapp.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.bookifyapp.presentation.Screen
import com.bookifyapp.presentation.home.HomeScreen
import com.bookifyapp.presentation.SettingsScreen
import com.bookifyapp.presentation.profile.ProfileScreen
import com.bookifyapp.presentation.profile.ProfileViewModel
import com.bookifyapp.presentation.library.addBook.BookAddingViewModel
import com.bookifyapp.presentation.library.addBook.BookSearchScreen
import com.bookifyapp.presentation.library.detailsBook.BookDetailsScreen
import com.bookifyapp.presentation.profile.edit.EditProfileScreen
import com.bookifyapp.navigation.bottomBar.BottomBarItem
import com.google.firebase.auth.FirebaseAuth
import com.bookifyapp.presentation.library.removeBook.BookRemovingScreen
import com.bookifyapp.presentation.library.removeBook.BookRemovingViewModel
import com.bookifyapp.presentation.group.GroupsScreen
import com.bookifyapp.presentation.group.ChatScreen
import com.bookifyapp.presentation.group.GroupInfoScreen
import com.bookifyapp.presentation.group.GroupOnMapScreen
import com.bookifyapp.presentation.group.GroupRequestsScreen
import com.bookifyapp.presentation.group.SearchGroupsScreen
import com.bookifyapp.presentation.group.seeAllGroupsOnMap.SeeAllGroupsOnMapScreen
import com.bookifyapp.presentation.library.LibraryScreen
import com.bookifyapp.presentation.library.LibraryViewModel
import com.bookifyapp.presentation.library.summary.BookSummaryScreen
import com.bookifyapp.presentation.profile.public_profile.PublicProfileScreen

@Composable
fun MainNavGraph(
    rootNavController: NavHostController,
    bottomNavController: NavHostController
){

    val profileViewModel: ProfileViewModel = hiltViewModel() // ViewModel specific Profile
    val bookAddingViewModel: BookAddingViewModel = hiltViewModel() // ViewModel specific BookSearch
    val libraryViewModel: LibraryViewModel = hiltViewModel()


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
                },
                seeAllGroupsOnMap = {
                    bottomNavController.navigate(Screen.SeeAllGroupsOnMap.route)
                }
            )
        }


        // 1A. Adauga noul ecran
        composable(route = Screen.SearchGroups.route) {
            SearchGroupsScreen(
                onBack = { bottomNavController.popBackStack() }
            )
        }


        composable(route = Screen.SeeAllGroupsOnMap.route){
            SeeAllGroupsOnMapScreen(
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
                },
                onClickViewGroupOnMap = { groupId, isGroupAdmin, latitude, longitude ->
                    bottomNavController.navigate(Screen.GroupOnMap.createRoute(groupId, isGroupAdmin, latitude, longitude))
                }
            )
        }



        composable(
            route = Screen.GroupOnMap.route,
            arguments = listOf(
                navArgument("groupId") { type = NavType.IntType },
                navArgument("isGroupAdmin") { type = NavType.BoolType },
                navArgument("latitude") {
                    type = NavType.StringType
                    nullable = true
                },
                navArgument("longitude") {
                    type = NavType.StringType
                    nullable = true
                }
            )
        ){entry ->
            val groupId = entry.arguments?.getInt("groupId") ?: 0
            val isGroupAdmin = entry.arguments?.getBoolean("isGroupAdmin") ?: false
            val latitude = entry.arguments?.getString("latitude")?.toDoubleOrNull()
            val longitude = entry.arguments?.getString("longitude")?.toDoubleOrNull()

            GroupOnMapScreen(
                onBack = { bottomNavController.popBackStack() },
                groupId = groupId,
                isGroupAdmin = isGroupAdmin,
                latitude = latitude,
                longitude = longitude
            )
        }

        // --------------------------


        composable(route = BottomBarItem.Profile.route) {
            LaunchedEffect(Unit) {
                profileViewModel.refreshBooksAndGroups()
            }

            ProfileScreen(
                onGroupClick = { groupId, adminId ->
                    bottomNavController.navigate(Screen.Chat.createRoute(groupId, adminId))
                },
                onRequestsClick = { groupId ->
                    bottomNavController.navigate(Screen.GroupRequests.createRoute(groupId))
                },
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

        composable(route = Screen.Library.route) {
            LaunchedEffect(Unit) {
                libraryViewModel.refreshBooks()
            }

            LibraryScreen(
                navController = bottomNavController,
                viewModel = libraryViewModel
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
                libraryViewModel = libraryViewModel,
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
                navController = bottomNavController,
                userId = userId,
                currentUserId = currentUserId,
                onBack = { bottomNavController.popBackStack() }
            )
        }

    }
}