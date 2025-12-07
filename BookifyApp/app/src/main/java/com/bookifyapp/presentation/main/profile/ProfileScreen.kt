//package com.bookifyapp.presentation.main.profile
//
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Delete
//import androidx.compose.material3.*
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.navigation.NavHostController
//import com.bookifyapp.data.remote.UserBookItem
//import com.bookifyapp.domain.model.Book
//import com.bookifyapp.presentation.Screen
//
//@Composable
//fun ProfileScreen(
//    navController: NavHostController,
//    viewModel: ProfileViewModel
//) {
//    val email = viewModel.email
//    val books: List<UserBookItem> = viewModel.userBookItems   // ← LISTA CORECTĂ
//
//    Box(
//        modifier = Modifier.fillMaxSize(),
//        contentAlignment = Alignment.TopCenter
//    ) {
//        Column(horizontalAlignment = Alignment.CenterHorizontally) {
//
//            Text(
//                text = "Your Library",
//                fontSize = 26.sp,
//                fontWeight = FontWeight.Bold
//            )
//
//            Spacer(modifier = Modifier.height(20.dp))
//
//            LazyColumn {
//                items(books) { book ->
//
//                    Row(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(horizontal = 20.dp, vertical = 12.dp),
//                        horizontalArrangement = Arrangement.End,
//                        verticalAlignment = Alignment.CenterVertically
//                    ) {
//
//                        Column (modifier = Modifier.weight(1f)){
//                            Text(book.title ?: "Unknown")
//                            Text(book.author ?: "Unknown author")
//                        }
//                        Column (modifier = Modifier.width(24.dp)){
//                            IconButton(
//                                onClick = {
//                                    navController.navigate(
//                                        Screen.BookRemove.createRoute(book.bookId)
//                                    )
//                                }
//                            ) {
//                                Icon(
//                                    imageVector = Icons.Default.Delete,
//                                    contentDescription = "Remove book"
//                                )
//                            }
//                        }
//
//                    }
//                }
//            }
//
//            Spacer(modifier = Modifier.height(20.dp))
//
//            Button(
//                onClick = { navController.navigate(Screen.BookSearch.route) }
//            ) {
//                Text("Add book")
//            }
//        }
//    }
//}

//package com.bookifyapp.presentation.main.profile
//
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Delete
//import androidx.compose.material3.*
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.navigation.NavHostController
//import com.bookifyapp.data.remote.UserBookItem
//import com.bookifyapp.presentation.Screen
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun ProfileScreen(
//    navController: NavHostController,
//    viewModel: ProfileViewModel
//) {
//    val books: List<UserBookItem> = viewModel.userBookItems
//    val email = viewModel.email
//
//    Scaffold(
//        topBar = {
//            CenterAlignedTopAppBar(
//                title = { Text("Your Library") }
//            )
//        }
//    ) { padding ->
//
//        Column(
//            modifier = Modifier
//                .padding(padding)
//                .fillMaxSize()
//                .padding(horizontal = 20.dp)
//        ) {
//
//            Spacer(modifier = Modifier.height(10.dp))
//
//            // ⭐ BUTTON: EDIT PROFILE
//            Button(
//                onClick = { navController.navigate(Screen.EditProfile.route) },
//                modifier = Modifier
//                    .align(Alignment.CenterHorizontally)
//                    .padding(bottom = 20.dp)
//            ) {
//                Text("Edit profile")
//            }
//
//            // ⭐ BOOK LIST
//            LazyColumn(
//                modifier = Modifier
//                    .weight(1f)    // ← face lista scrollabilă
//                    .fillMaxWidth()
//            ) {
//                items(books) { book ->
//
//                    Row(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(vertical = 10.dp),
//                        horizontalArrangement = Arrangement.SpaceBetween,
//                        verticalAlignment = Alignment.CenterVertically
//                    ) {
//
//                        Column(modifier = Modifier.weight(1f)) {
//                            Text(
//                                book.title ?: "Unknown",
//                                fontWeight = FontWeight.Medium
//                            )
//                            Text(
//                                book.author ?: "Unknown author",
//                                fontSize = 14.sp
//                            )
//                        }
//
//                        IconButton(
//                            onClick = {
//                                navController.navigate(
//                                    Screen.BookRemove.createRoute(book.bookId)
//                                )
//                            }
//                        ) {
//                            Icon(
//                                imageVector = Icons.Default.Delete,
//                                contentDescription = "Remove book"
//                            )
//                        }
//                    }
//                }
//            }
//
//            // ⭐ ADD BOOK BUTTON
//            Button(
//                onClick = { navController.navigate(Screen.BookSearch.route) },
//                modifier = Modifier
//                    .align(Alignment.CenterHorizontally)
//                    .padding(vertical = 14.dp)
//            ) {
//                Text("Add book")
//            }
//        }
//    }
//}

//package com.bookifyapp.presentation.main.profile
//
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.lazy.LazyColumn
//import androidx.compose.foundation.lazy.items
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.filled.Delete
//import androidx.compose.material3.*
//import androidx.compose.runtime.Composable
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.text.font.FontWeight
//import androidx.compose.ui.unit.dp
//import androidx.compose.ui.unit.sp
//import androidx.navigation.NavHostController
//import com.bookifyapp.data.remote.UserBookItem
//import com.bookifyapp.presentation.Screen
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun ProfileScreen(
//    navController: NavHostController,
//    viewModel: ProfileViewModel
//) {
//    val books: List<UserBookItem> = viewModel.userBookItems
//
//    val email = viewModel.email
//    val username = viewModel.username
//    val bio = viewModel.bio
//    val country = viewModel.country
//
//    Scaffold(
//        topBar = {
//            CenterAlignedTopAppBar(
//                title = { Text("Profile") }
//            )
//        }
//    ) { padding ->
//
//        Column(
//            modifier = Modifier
//                .padding(padding)
//                .fillMaxSize()
//                .padding(horizontal = 20.dp)
//        ) {
//
//            Spacer(modifier = Modifier.height(10.dp))
//
//            // USER INFO SECTION
//            Card(
//                modifier = Modifier.fillMaxWidth(),
//                colors = CardDefaults.cardColors(
//                    containerColor = MaterialTheme.colorScheme.surfaceVariant
//                )
//            ) {
//                Column(modifier = Modifier.padding(16.dp)) {
//                    Text("Email: $email", fontSize = 14.sp)
//                    Text("Username: $username", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
//                    Text("Bio: $bio", fontSize = 14.sp)
//                    Text("Country: $country", fontSize = 14.sp)
//
//                    Spacer(modifier = Modifier.height(10.dp))
//
//                    Button(
//                        onClick = { navController.navigate(Screen.EditProfile.route) },
//                        modifier = Modifier.align(Alignment.End)
//                    ) {
//                        Text("Edit profile")
//                    }
//                }
//            }
//
//            Spacer(modifier = Modifier.height(20.dp))
//
//
//            // BOOK LIST SECTION
//            Text(
//                text = "Your Library",
//                fontWeight = FontWeight.Bold,
//                fontSize = 20.sp
//            )
//
//            Spacer(modifier = Modifier.height(10.dp))
//
//            LazyColumn(
//                modifier = Modifier
//                    .weight(1f)
//                    .fillMaxWidth()
//            ) {
//                items(books) { book ->
//
//                    Row(
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .padding(vertical = 10.dp),
//                        horizontalArrangement = Arrangement.SpaceBetween,
//                        verticalAlignment = Alignment.CenterVertically
//                    ) {
//
//                        Column(modifier = Modifier.weight(1f)) {
//                            Text(
//                                book.title ?: "Unknown",
//                                fontWeight = FontWeight.Medium
//                            )
//                            Text(
//                                book.author ?: "Unknown author",
//                                fontSize = 14.sp
//                            )
//                        }
//
//                        IconButton(
//                            onClick = {
//                                navController.navigate(
//                                    Screen.BookRemove.createRoute(book.bookId)
//                                )
//                            }
//                        ) {
//                            Icon(
//                                imageVector = Icons.Default.Delete,
//                                contentDescription = "Remove book"
//                            )
//                        }
//                    }
//                }
//            }
//
//            // ADD BOOK BUTTON
//            Button(
//                onClick = { navController.navigate(Screen.BookSearch.route) },
//                modifier = Modifier
//                    .align(Alignment.CenterHorizontally)
//                    .padding(vertical = 14.dp)
//            ) {
//                Text("Add book")
//            }
//        }
//    }
//}

package com.bookifyapp.presentation.main.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.bookifyapp.presentation.Screen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavHostController,
    viewModel: ProfileViewModel
) {
    val books = viewModel.filteredBooks

    val scrollState = rememberScrollState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Profile") }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {

            Column(
                modifier = Modifier
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp)
            ) {

                Spacer(modifier = Modifier.height(10.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Email: ${viewModel.email}")
                        Text("Username: ${viewModel.username}")
                        Text("Bio: ${viewModel.bio}")
                        Text("Country: ${viewModel.country}")

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = { navController.navigate(Screen.EditProfile.route) },
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text("Edit profile")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp)
                ) {

                    Text(
                        text = "Your Library",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        modifier = Modifier.weight(1f)
                    )

                    Box {
                        Text(
                            text = if (viewModel.selectedFilter == "All") "Filter ▼" else "${viewModel.selectedFilter} ▼",
                            modifier = Modifier
                                .clickable { viewModel.expanded = true }
                                .padding(8.dp),
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )

                        DropdownMenu(
                            expanded = viewModel.expanded,
                            onDismissRequest = { viewModel.expanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("All Books") },
                                onClick = { viewModel.updateFilter("All") }
                            )
                            DropdownMenuItem(
                                text = { Text("To read") },
                                onClick = { viewModel.updateFilter("To read") }
                            )
                            DropdownMenuItem(
                                text = { Text("In-Progress") },
                                onClick = { viewModel.updateFilter("In-Progress") }
                            )
                            DropdownMenuItem(
                                text = { Text("Read") },
                                onClick = { viewModel.updateFilter("Read") }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {
                items(books) { book ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = { navController.navigate(Screen.BookDetails.createRoute(book.bookId)) })
                        ) {
                            Text(book.title ?: "Unknown", fontWeight = FontWeight.Medium)
                            Text(book.author ?: "Unknown author", fontSize = 14.sp)
                        }

                        IconButton(
                            onClick = {
                                navController.navigate(
                                    Screen.BookRemove.createRoute(book.bookId)
                                )
                            }
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete")
                        }
                    }
                }
            }

            Button(
                onClick = { navController.navigate(Screen.BookSearch.route) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text("Add book")
            }
        }
    }
}