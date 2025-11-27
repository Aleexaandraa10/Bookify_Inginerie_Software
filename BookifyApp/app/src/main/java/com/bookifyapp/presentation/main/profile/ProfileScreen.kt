package com.bookifyapp.presentation.main.profile

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.bookifyapp.presentation.Screen

@Composable
fun ProfileScreen(
    navController: NavHostController,
    viewModel: ProfileViewModel
){
    val email = viewModel.email ?: "No user logged in"
    val books = viewModel.books


    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally){
            Text(
                text = "Profile Screen",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "SQL User ID: ${viewModel.sqlUserId ?: "loading..."}",
                fontSize = 16.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Logged in as: $email",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(30.dp))
            Text(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                text = "Read books:"
            )

            LazyColumn{
                items(books) {book ->
                    Column {
                        Text(text = book.title, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            text = book.authorName?.joinToString(", ") ?: "Autor necunoscut",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                }
            }

            Button(onClick = {navController.navigate(route = Screen.BookSearch.route)}) {
                Text(text = "Add book")
            }
        }
    }
}
