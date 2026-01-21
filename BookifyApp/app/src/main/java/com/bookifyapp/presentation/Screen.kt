package com.bookifyapp.presentation

sealed class Screen(val route: String) {

    // =============================================================================================
    //                                                  USER
    // =============================================================================================
    object Login: Screen("login_screen")
    object Register: Screen("register_screen")
    object Home: Screen("home_screen")
    object Settings: Screen("settings_screen")
    object Profile: Screen("profile_screen")
    object Library: Screen("library_screen")
    object EditProfile : Screen("edit_profile_screen")

    // Vizualizare profil membru
    object PublicProfile {
        const val route = "public_profile/{userId}"
        fun createRoute(userId: Int) = "public_profile/$userId"
    }

    // =============================================================================================
    //                                            BOOKS
    // =============================================================================================
    object BookSearch: Screen("book_search_screen")
    object BookRemove : Screen("book_remove_screen/{bookId}") {
        fun createRoute(bookId: Int) = "book_remove_screen/$bookId"
    }
    object BookDetails: Screen("book_details_screen/{book_id}"){
        fun createRoute(bookId: Int) = "book_details_screen/$bookId"
    }

    // =============================================================================================
    //                                          GROUPS
    // =============================================================================================

//        object ForgotPasswordScreen: Screen("forgot_password_screen")
//    object Chat : Screen("chat_screen/{groupId}") {
//        fun createRoute(groupId: Int) = "chat_screen/$groupId"
//    }
    object SearchGroups : Screen("search_groups_screen")


    object SeeAllGroupsOnMap : Screen("see_all_groups_on_map_screen")


    object GroupRequests : Screen("group_requests/{groupId}") {
        fun createRoute(groupId: Int) = "group_requests/$groupId"
    }

    // Chat primeste acum si adminId
    object Chat : Screen("chat_screen/{groupId}/{adminId}") {
        fun createRoute(groupId: Int, adminId: Int) = "chat_screen/$groupId/$adminId"
    }

    // GroupInfo la fel
    object GroupInfo : Screen("group_info/{groupId}/{adminId}") {
        fun createRoute(groupId: Int, adminId: Int) = "group_info/$groupId/$adminId"
    }


    object GroupOnMap : Screen("group_on_map_screen/{groupId}/{isGroupAdmin}/{latitude}/{longitude}"){
        fun createRoute(groupId: Int, isGroupAdmin: Boolean, latitude: Double?, longitude: Double?) = "group_on_map_screen/$groupId/$isGroupAdmin/$latitude/$longitude"
    }

    // =============================================================================================
    //                                            AI
    // =============================================================================================
    object BookSummary : Screen("book_summary_screen/{bookId}") {
        fun createRoute(bookId: Int) = "book_summary_screen/$bookId"
    }

}