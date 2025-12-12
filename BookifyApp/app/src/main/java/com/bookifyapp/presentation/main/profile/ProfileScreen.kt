package com.bookifyapp.presentation.main.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.bookifyapp.presentation.main.profile.edit.components.BookifyDropdown
import com.bookifyapp.presentation.main.profile.edit.components.ProfileInfoCard
import com.bookifyapp.presentation.ui.theme.BookifyScreen


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavHostController,
    viewModel: ProfileViewModel
) {
    val books = viewModel.filteredBooks

    Scaffold { padding ->

        BookifyScreen(
            cardWidthFraction = 1.00f,
            centered = false
        ) {

            // PROFILE INFO
            ProfileInfoCard(
                email = viewModel.email,
                username = viewModel.username,
                bio = viewModel.bio,
                country = viewModel.country,
                onEditClick = {
                    navController.navigate(Screen.EditProfile.route)
                }
            )

            Spacer(Modifier.height(28.dp))

            // LIBRARY HEADER + FILTER
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Your Library",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f)
                )

                BookifyDropdown(
                    options = listOf(
                        "All Books",
                        "To read",
                        "In-Progress",
                        "Read"
                    ),
                    selected = viewModel.selectedFilter,
                    onSelected = viewModel::updateFilter
                )
            }

            Spacer(Modifier.height(12.dp))

            // BOOK LIST
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f) //
            ) {
                items(books) { book ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    navController.navigate(
                                        Screen.BookDetails.createRoute(book.bookId)
                                    )
                                }
                        ) {
                            Text(book.title ?: "Unknown", fontWeight = FontWeight.Medium)
                            Text(
                                book.author ?: "Unknown author",
                                style = MaterialTheme.typography.bodySmall
                            )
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

            Spacer(Modifier.height(16.dp))

            // ADD BOOK
            Button(
                onClick = { navController.navigate(Screen.BookSearch.route) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(18.dp),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 2.dp,
                    pressedElevation = 8.dp,
                    hoveredElevation = 6.dp
                )
            ) {
                Text("Add book")
            }
        }
    }
}

