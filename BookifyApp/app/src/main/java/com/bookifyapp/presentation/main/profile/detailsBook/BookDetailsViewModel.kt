package com.bookifyapp.presentation.main.profile.detailsBook

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookifyapp.data.local.UserPreferences
import com.bookifyapp.data.remote.BackendApi
import com.bookifyapp.data.remote.UpdateBookDetailsRequest
import com.bookifyapp.data.remote.UserBooksDetails
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookDetailsViewModel @Inject constructor(
    private val backendApi: BackendApi,
    private val userPrefs: UserPreferences,
    private val savedStateHandle: SavedStateHandle
): ViewModel() {


    val _state = MutableStateFlow(BookDetailsState())
    val state: StateFlow<BookDetailsState> = _state


    private val bookId: Int = savedStateHandle["book_id"] ?: -1

    var title = ""
    var author = ""
    var status by mutableStateOf("")
    var rating by mutableStateOf(1)
    var notes by mutableStateOf("")
    var currentPage by mutableStateOf(1)
    var privacy by mutableStateOf("")

    init {
        loadBookDetails()
    }


    fun onStatusChanged(newStatus: String) {
        status = newStatus
    }

    fun saveBookDetailsChanges(){
        viewModelScope.launch {

            try{

                val userId = userPrefs.sqlUserIdFlow.first()!!

                val resp = backendApi.updateBookDetails(
                    UpdateBookDetailsRequest(
                            userId = userId,
                            bookId = bookId,
                            status = status,
                            rating = rating,
                            notes = notes,
                            currentPage = currentPage,
                            privacy = privacy
                    )
                )

                Log.d("BookDetailsViewModel", "saveBookDetailsChanges: $resp")

                _state.value = BookDetailsState(successMessage = resp.message)

            } catch (e: Exception){
                _state.value = BookDetailsState(errorMessage = e.message)
            }

        }
    }


    fun loadBookDetails() {
        viewModelScope.launch {
            try {
                val userId = userPrefs.sqlUserIdFlow.first()!!

                val userBook = backendApi.getUserBook(userId = userId, bookId = bookId)
                val book = backendApi.getBook(bookId)

                title = book.title ?: ""
                author = book.author ?: ""
                status = userBook.userBooks.status
                rating = userBook.userBooks.rating ?: 1
                notes = userBook.userBooks.notes ?: ""
                currentPage = userBook.userBooks.currentPage ?: 1
                privacy = userBook.userBooks.privacy ?: ""

                Log.d("BookDetailsViewModel", "loadBookDetails: ${userBook.userBooks.status}")
                Log.d("BookDetailsViewModel", "loadBookDetails: ${userBook.userBooks.rating}")
                Log.d("BookDetailsViewModel", "loadBookDetails: ${userBook.userBooks.notes}")
                Log.d("BookDetailsViewModel", "loadBookDetails: ${userBook.userBooks.currentPage}")


                _state.value = BookDetailsState(successMessage = "Successfully loaded")
            } catch (e: Exception) {
                Log.d("BookDetailsViewModel", "Error: ${e.message} ${e.cause}")
                _state.value = BookDetailsState(errorMessage = e.message)
            }
        }
    }




}

data class BookDetailsState(
    val successMessage: String? = null,
    val errorMessage: String? = null
)