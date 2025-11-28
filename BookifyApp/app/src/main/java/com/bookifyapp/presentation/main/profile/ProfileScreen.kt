package com.bookifyapp.presentation.main.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.bookifyapp.data.remote.UserBookItem
import com.bookifyapp.domain.model.Book
import com.bookifyapp.presentation.Screen

@Composable
fun ProfileScreen(
    navController: NavHostController,
    viewModel: ProfileViewModel
) {
    val email = viewModel.email
    val books: List<UserBookItem> = viewModel.userBookItems   // ← LISTA CORECTĂ

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {

            Text(
                text = "Your Library",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(20.dp))

            LazyColumn {
                items(books) { book ->

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Column (modifier = Modifier.weight(1f)){
                            Text(book.title ?: "Unknown")
                            Text(book.author ?: "Unknown author")
                        }
                        Column (modifier = Modifier.width(24.dp)){
                            IconButton(
                                onClick = {
                                    navController.navigate(
                                        Screen.BookRemove.createRoute(book.bookId)
                                    )
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Remove book"
                                )
                            }
                        }

                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = { navController.navigate(Screen.BookSearch.route) }
            ) {
                Text("Add book")
            }
        }
    }
}


