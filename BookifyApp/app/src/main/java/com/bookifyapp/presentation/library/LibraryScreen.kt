package com.bookifyapp.presentation.library

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.bookifyapp.presentation.Screen
import com.bookifyapp.presentation.profile.edit.components.BookifyDropdown
import com.bookifyapp.presentation.components.BookItem
import com.bookifyapp.presentation.ui.theme.BookifyScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    navController: NavHostController,
    viewModel: LibraryViewModel
) {
    val books = viewModel.filteredBooks

    Scaffold{ padding ->

        BookifyScreen{
            // LIBRARY HEADER + FILTER
            Row(
                modifier = Modifier.fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Your Library",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f)
                )

                BookifyDropdown(
                    options = listOf(
                        "All Books",
                        "To read",
                        "In Progress",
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
                    .weight(1f)
                    .padding(horizontal = 24.dp)
            ) {
                items(
                    items = books,
                    key = { it.bookId } // dacă ai bookId stabil
                ) { book ->

                    BookItem(
                        title = book.title,
                        coverUrl = book.coverUrl,
                        author = book.author,
                        canDelete = true,
                        onClick = { navController.navigate(Screen.BookDetails.createRoute(book.bookId)) },
                        onSummaryClick = { navController.navigate(Screen.BookSummary.createRoute(book.bookId)) },
                        onDeleteClick = { navController.navigate(Screen.BookRemove.createRoute(book.bookId)) }
                    )

                }
            }


            // ADD BOOK
            Button(
                onClick = { navController.navigate(Screen.BookSearch.route) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                shape = RoundedCornerShape(
                    topStart = 25.dp,
                    topEnd = 25.dp
                )
            ) {
                Text("Add book",
                    style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}

