package com.bookifyapp.presentation.profile.public_profile

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import com.bookifyapp.presentation.Screen
import com.bookifyapp.presentation.components.BookItem
import com.bookifyapp.presentation.ui.theme.SoftBeige

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicProfileScreen(
    navController: NavHostController,
    userId: Int,
    currentUserId: Int,
    onBack: () -> Unit,
    viewModel: PublicProfileViewModel = hiltViewModel()
) {
    val context = LocalContext.current

    // Set the current user ID first
    LaunchedEffect(currentUserId) {
        viewModel.setCurrentUserId(currentUserId)
        viewModel.loadMyBooks()
    }

    // Load profile + books
    LaunchedEffect(userId) {
        viewModel.loadPublicProfile(userId)
    }

    // Toast messages (already in library / added etc.)
    LaunchedEffect(viewModel.toastMessage) {
        viewModel.toastMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    val statuses = listOf("ALL", "To read", "In Progress", "Read")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("User profile", style = MaterialTheme.typography.titleMedium) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp)
                .background(MaterialTheme.colorScheme.surface)
        ) {

            // Loading / Error
            if (viewModel.isLoading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(12.dp))
            }

            viewModel.errorMessage?.let { err ->
                Text(text = err, color = MaterialTheme.colorScheme.error)
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Profile card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    //  Profile picture
                    val profileImageUrl = viewModel.user?.photoUrl

                    if (!profileImageUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = profileImageUrl,
                            contentDescription = "User Photo",
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Image(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Default User",
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(SoftBeige)
                                .padding(14.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    // User details (username, bio, country)
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        val username = viewModel.user?.username?.takeIf { it.isNotBlank() } ?: "Unknown"
                        Text(
                            text = "@$username",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        val bio = viewModel.user?.bio?.takeIf { it.isNotBlank() } ?: "No bio"
                        Text(text = bio, style = MaterialTheme.typography.bodySmall, color = Color.Gray)

                        Spacer(modifier = Modifier.height(6.dp))

                        val country = viewModel.user?.country?.takeIf { it.isNotBlank() } ?: "Unknown country"
                        Text(text = country, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }


            Spacer(modifier = Modifier.height(16.dp))

            // Filter row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Public library",
                    modifier = Modifier.padding(top = 6.dp),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                Box {
                    OutlinedButton(
                        onClick = { viewModel.toggleDropdown() },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            viewModel.selectedFilter,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    DropdownMenu(
                        expanded = viewModel.expanded,
                        onDismissRequest = { viewModel.toggleDropdown() }
                    ) {
                        statuses.forEach { status ->
                            DropdownMenuItem(
                                text = { Text(status,
                                    style = MaterialTheme.typography.bodySmall,
                                    color= MaterialTheme.colorScheme.onPrimary) },
                                onClick = { viewModel.updateFilter(userId, status) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Books list
            if (!viewModel.isLoading && viewModel.publicBooks.isEmpty()) {
                Text(
                    text = "This user hasn't shared any books yet.",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall
                )
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(viewModel.publicBooks) { book ->
                        BookItem(
                            title = book.title,
                            coverUrl = book.coverUrl,
                            author = book.author,
                            onClick = { viewModel.onPublicBookClick(book) },
                            canDelete = false,
                            onSummaryClick = { navController.navigate(Screen.BookSummary.createRoute(book.bookId)) },
                        )
                    }
                }
            }
        }

        // Confirm add dialog
        viewModel.pendingAddBook?.let { _ ->
            AlertDialog(
                onDismissRequest = { viewModel.dismissAddDialog() },
                title = { Text("Add to your library?") },
                text = {
                    Text(
                        buildString {
                            append("Do you want to add \\\"${viewModel.pendingAddBook?.title}\\\" to your library?\n")
                        }
                    )
                },
                confirmButton = {
                    TextButton(onClick = { viewModel.confirmAddToLibrary() }) {
                        Text("Yes")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { viewModel.dismissAddDialog() }) {
                        Text("No")
                    }
                },
                containerColor = MaterialTheme.colorScheme.surface
            )
        }
    }
}
