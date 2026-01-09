package com.bookifyapp.presentation.profile.public_profile

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.bookifyapp.data.dto.userbooks.PublicBookDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublicProfileScreen(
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
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    val username = viewModel.user?.username?.takeIf { it.isNotBlank() } ?: "Unknown"
                    Text(
                        text = "@$username",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    val email = viewModel.user?.email?.takeIf { it.isNotBlank() }
                    if (email != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = email,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val bio = viewModel.user?.bio?.takeIf { it.isNotBlank() } ?: "No bio"
                    Text(text = bio, style = MaterialTheme.typography.bodySmall, color = Color.Gray)

                    Spacer(modifier = Modifier.height(6.dp))

                    val country = viewModel.user?.country?.takeIf { it.isNotBlank() } ?: "Unknown country"
                    Text(text = "${country}", style = MaterialTheme.typography.bodySmall)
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
                                text = { Text(status, style = MaterialTheme.typography.bodySmall) },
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
                        PublicBookItem(
                            book = book,
                            onClick = { viewModel.onPublicBookClick(book) }
                        )
                    }
                }
            }
        }

        // Confirm add dialog
        viewModel.pendingAddBook?.let { book ->
            AlertDialog(
                onDismissRequest = { viewModel.dismissAddDialog() },
                title = { Text("Add to your library?") },
                text = {
                    Text(
                        buildString {
                            append("Do you want to add this book to your library?\n\n")
                            append(book.title)
                            if (!book.author.isNullOrBlank()) {
                                append("\n")
                                append(book.author)
                            }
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
                }
            )
        }
    }
}

@Composable
private fun PublicBookItem(
    book: PublicBookDto,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = book.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )

            book.author?.takeIf { it.isNotBlank() }?.let {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = book.status,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}