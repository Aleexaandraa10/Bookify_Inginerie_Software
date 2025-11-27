package com.bookifyapp.presentation.main.profile.addBook

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import com.bookifyapp.domain.model.Book
import com.bookifyapp.presentation.main.profile.ProfileViewModel
import kotlinx.coroutines.launch
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext

//import coil.compose.rememberAsyncImagePainter

@Composable
fun BookSearchScreen(
    navController: NavHostController,
    profileViewModel: ProfileViewModel,
    bookAddingViewModel: BookAddingViewModel
){
    val context = LocalContext.current
    val scope = rememberCoroutineScope()


    Column{
        OutlinedTextField(
            label = { Text("Title") },
            value = bookAddingViewModel.title,
            onValueChange = { bookAddingViewModel.onTitleChange(it) },
        )
        OutlinedTextField(
            label = { Text("Author Name") },
            value = bookAddingViewModel.authorName,
            onValueChange = { bookAddingViewModel.onAuthorNameChange(it) },
        )
        Button(onClick = bookAddingViewModel::searchBooksToAdd) {
            Text("Search")
        }

        val state = bookAddingViewModel.booksState

        if(state.isLoading) {
            CircularProgressIndicator()
        }

        if(state.error.isNotBlank()){

            Text(
                text = state.error,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxSize()
                    .padding(horizontal = 20.dp)
                    .align(Alignment.CenterHorizontally)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
//        LazyColumn(modifier = Modifier.fillMaxSize()) {
//            items(state.books) { book ->
//                BookItem(book = book, onClick = {
//                    //TODO: Show Book Details using OpenLibraryAPI
//                    //navController.navigate("book_details/${book.title}")
//                    profileViewModel.addBook(book)
//                })
//            }
//        }
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(state.books) { book ->
                BookItem(book = book, onClick = {

                    scope.launch {
                        val msg = bookAddingViewModel.addBookToLibrary(book)

                        Toast.makeText(
                            context,
                            msg,
                            Toast.LENGTH_SHORT
                        ).show()

                        profileViewModel.refreshBooks()
                        navController.popBackStack()
                    }
                })

            }
        }


    }
}


@Composable
fun BookItem(book: Book, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp)
    ) {
//        // Coperta
//        if (book.cover_i != null) {
//            Image(
//                painter = rememberAsyncImagePainter(getCoverUrl(book.cover_i)),
//                contentDescription = book.title,
//                modifier = Modifier.size(60.dp)
//            )
//        }

//        Spacer(modifier = Modifier.width(16.dp))

        // Titlu și autor
        Column {
            Text(text = book.title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = book.authorName?.joinToString(", ") ?: "Autor necunoscut",
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}