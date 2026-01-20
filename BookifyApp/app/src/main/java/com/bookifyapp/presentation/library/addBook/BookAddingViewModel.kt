package com.bookifyapp.presentation.library.addBook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookifyapp.common.Resource
import com.bookifyapp.common.UserPreferences
import com.bookifyapp.data.remote.AddBookToUserRequest
import com.bookifyapp.data.remote.AddOrGetBookRequest
import com.bookifyapp.data.remote.BackendApi
import com.bookifyapp.domain.model.Book
import com.bookifyapp.domain.usecase.SearchBooksToAddUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.bookifyapp.domain.model.RecommendedBook
import com.bookifyapp.domain.model.TopRatedBook
import kotlinx.coroutines.launch


@HiltViewModel
class BookAddingViewModel @Inject constructor(
    private val searchBooksToAddUseCase: SearchBooksToAddUseCase,
    private val backendApi: BackendApi,//ne va da ce este in AppModule
    private val userPrefs: UserPreferences
) : ViewModel() {

    var title by mutableStateOf("")
        private set

    var authorName by mutableStateOf("")
        private set

    var booksState by mutableStateOf(BookListState())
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

            val openLibraryId = book.key.removePrefix("/works/")

            val savedBook = backendApi.addOrGetBook(
                AddOrGetBookRequest(
                    openLibraryId = openLibraryId,
                    title = book.title,
                    author = book.authorName.joinToString(", "),
                    coverUrl = book.coverUrl,
                    publishedYear = null,
                    language = null
                )
            )

            val response = backendApi.addBookToUser(
                AddBookToUserRequest(
                    userId = userId,
                    bookId = savedBook.bookId,
                    status = "To read"
                )
            )

            response.message

        } catch (e: Exception) {
            e.printStackTrace()
            "Error adding book"
        }
    }
    fun addRecommendedToLibrary(rec: RecommendedBook) {
        viewModelScope.launch {
            val book = Book(
                authorName = listOf(rec.author ?: "Unknown author"),
                key = "/works/" + (rec.openLibraryId ?: "").removePrefix("/works/"),
                title = rec.title,
                coverUrl = rec.coverUrl
            )

            addBookToLibrary(book)
        }
    }


    fun addTopRatedBookToLibrary(rec: TopRatedBook) {
        viewModelScope.launch {
            val book = Book(
                authorName = listOf(rec.author ?: "Unknown author"),
                key = "/works/" + (rec.openLibraryId ?: "").removePrefix("/works/"),
                title = rec.title,
                coverUrl = rec.coverUrl
            )

            addBookToLibrary(book)
        }
    }

}
