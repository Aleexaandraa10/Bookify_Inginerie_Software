//package com.bookifyapp.presentation.main.profile.addBook
//
//import android.util.Log
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.setValue
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import com.bookifyapp.common.Resource
//import com.bookifyapp.domain.use_case.SearchBooksToAddUseCase
//import dagger.hilt.android.lifecycle.HiltViewModel
//import javax.inject.Inject
//import kotlinx.coroutines.flow.launchIn
//import kotlinx.coroutines.flow.onEach
//
//@HiltViewModel
//class BookAddingViewModel @Inject constructor(
//    private val searchBooksToAddUseCase: SearchBooksToAddUseCase
//): ViewModel() {
//    var title by mutableStateOf("")
//        private set
//
//    var authorName by  mutableStateOf("")
//        private set
//
//    var booksState by mutableStateOf(BookListState())
//        private set
//
//    fun onTitleChange(newTitle: String) {
//        title = newTitle
//    }
//
//    fun onAuthorNameChange(newAuthorName: String) {
//        authorName = newAuthorName
//    }
//
//    fun searchBooksToAdd() {
//        searchBooksToAddUseCase(
//            title = title,
//            authorName = authorName
//        ).onEach { result->
//            booksState = when(result) {
//                is Resource.Success -> {
//                    Log.d("TAG", "searchBooksToAdd: ${result.data}")
//                    BookListState(books = result.data ?: emptyList())
//                }
//                is Resource.Error -> BookListState(error = result.message ?: "Error")
//                is Resource.Loading -> BookListState(isLoading = true)
//            }
//        }.launchIn(viewModelScope)
//    }
//}
package com.bookifyapp.presentation.main.profile.addBook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookifyapp.common.Resource
import com.bookifyapp.data.local.UserPreferences
import com.bookifyapp.data.remote.AddBookToUserRequest
import com.bookifyapp.data.remote.AddOrGetBookRequest
import com.bookifyapp.data.remote.BackendApi
import com.bookifyapp.domain.model.Book
import com.bookifyapp.domain.use_case.SearchBooksToAddUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue


@HiltViewModel
class BookAddingViewModel @Inject constructor(
    private val searchBooksToAddUseCase: SearchBooksToAddUseCase,
    private val backendApi: BackendApi,
    private val userPrefs: UserPreferences
) : ViewModel() {

    var title by androidx.compose.runtime.mutableStateOf("")
        private set

    var authorName by androidx.compose.runtime.mutableStateOf("")
        private set

    var booksState by androidx.compose.runtime.mutableStateOf(BookListState())
        private set

    fun onTitleChange(newTitle: String) { title = newTitle }
    fun onAuthorNameChange(newAuthorName: String) { authorName = newAuthorName }

    // SEARCH
    fun searchBooksToAdd() {
        searchBooksToAddUseCase(
            title = title,
            authorName = authorName
        ).onEach { result ->
            booksState = when (result) {
                is Resource.Success -> BookListState(books = result.data ?: emptyList())
                is Resource.Error -> BookListState(error = result.message ?: "Error")
                is Resource.Loading -> BookListState(isLoading = true)
            }
        }.launchIn(viewModelScope)
    }
    
    suspend fun addBookToLibrary(book: Book): String {
        return try {
            val userId = userPrefs.sqlUserIdFlow.first() ?: return "User not logged in"

            // 1. Save or get book from Books table
            val savedBook = backendApi.addOrGetBook(
                AddOrGetBookRequest(
                    openLibraryId = book.key,
                    title = book.title,
                    author = book.authorName.joinToString(", "),
                    coverUrl = "",
                    publishedYear = null,
                    language = null
                )
            )

            // 2. Add relation in UserBooks — acum primim MessageResponse!!
            val response = backendApi.addBookToUser(
                AddBookToUserRequest(
                    userId = userId,
                    bookId = savedBook.bookId,
                    status = "to_read"
                )
            )

            // întoarcem mesajul exact de la backend
            response.message

        } catch (e: Exception) {
            e.printStackTrace()
            "Error adding book"
        }
    }


}
