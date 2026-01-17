package com.bookifyapp.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.bookifyapp.presentation.Screen
import com.bookifyapp.presentation.ui.theme.BookifyScreen
import com.bookifyapp.presentation.ui.theme.SoftBeige
import com.bookifyapp.presentation.components.GroupItem

@Composable
fun ProfileScreen(
    onGroupClick: (Int, Int) -> Unit,
    onRequestsClick: (Int) -> Unit,
    navController: NavHostController,
    viewModel: ProfileViewModel
) {
    Scaffold { padding ->
        BookifyScreen(
            modifier = Modifier.padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // --- SECTIUNEA HEADER ---
                item {
                    if (viewModel.photoUrl.isNotBlank()) {
                        AsyncImage(
                            model = viewModel.photoUrl,
                            contentDescription = "User Photo",
                            modifier = Modifier
                                .size(96.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Default User",
                            modifier = Modifier
                                .size(96.dp)
                                .clip(CircleShape)
                                .background(SoftBeige)
                                .padding(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = viewModel.username.ifBlank { "Username" },
                        style = MaterialTheme.typography.bodyLarge
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (viewModel.bio.isNotBlank()) {
                        Text(
                            text = viewModel.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = "No bio yet",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            navController.navigate(Screen.EditProfile.route)
                        }
                    ) {
                        Text("Edit Profile")
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }

                // --- SECTIUNEA BOOKS ---
                item {
                    Text(
                        text = "Books",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.fillMaxWidth() // Fără align(Start) în item
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    HorizontalDivider(
                        thickness = 0.6.dp,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    if (viewModel.userBookItems.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("You don't have any books yet")
                            TextButton(onClick = { navController.navigate(Screen.BookSearch.route) }) {
                                Text("Add books")
                            }
                        }
                    } else {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth().height(130.dp) // Înălțime fixă obligatorie!
                        ) {
                            items(viewModel.userBookItems) { book ->
                                AsyncImage(
                                    model = book.coverUrl,
                                    contentDescription = book.title,
                                    modifier = Modifier
                                        .width(90.dp)
                                        .fillMaxHeight()
                                        .clip(MaterialTheme.shapes.small)
                                        .clickable { navController.navigate(Screen.BookDetails.createRoute(book.bookId)) },
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }

                // --- SECTIUNEA GROUPS ---
                item {
                    HorizontalDivider(
                        thickness = 0.6.dp,
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "My Groups",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (viewModel.userGroupItems.isEmpty()) {
                    item {
                        Text(
                            text = "You haven't joined any groups yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                } else {
                    items(viewModel.userGroupItems) { group ->
                        GroupItem(
                            group = group,
                            currentUserId = viewModel.sqlUserId ?: 0,
                            onClick = { onGroupClick(group.id, group.adminId) },
                            onAdminClick = { onRequestsClick(group.id) },
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }

                item { Spacer(Modifier.height(32.dp)) }
            }
        }
    }
}