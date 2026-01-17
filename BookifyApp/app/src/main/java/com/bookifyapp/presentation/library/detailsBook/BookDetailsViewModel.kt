package com.bookifyapp.presentation.library.detailsBook

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookifyapp.common.UserPreferences
import com.bookifyapp.data.remote.BackendApi
import com.bookifyapp.data.remote.UpdateBookDetailsRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookDetailsViewModel @Inject constructor(
    private val backendApi: BackendApi,
    private val userPrefs: UserPreferences,
    savedStateHandle: SavedStateHandle
): ViewModel() {


    val _state = MutableStateFlow(BookDetailsState())
    val state: StateFlow<BookDetailsState> = _state


    private val bookId: Int = savedStateHandle["book_id"] ?: -1

    var title = ""
    var author = ""
    var coverUrl = ""
    var status by mutableStateOf("")
    var rating by mutableIntStateOf(1)
    var notes by mutableStateOf("")
    var currentPage by mutableIntStateOf(1)
    var privacy by mutableStateOf("")

    var editMode by mutableStateOf(false)
        private set

    private var initialStatus: String = ""
    private var initialRating: Int = 1
    private var initialNotes: String = ""
    private var initialCurrentPage: Int = 1
    private var initialPrivacy: String = ""
    fun startEditing() {
        editMode = true
    }

    fun cancelEditing() {
        // revii la valorile inițiale (opțional, dar recomandat)
        status = initialStatus
        rating = initialRating
        notes = initialNotes
        currentPage = initialCurrentPage
        privacy = initialPrivacy
        editMode = false
    }

    fun hasUnsavedChanges(): Boolean {
        return status != initialStatus ||
                rating != initialRating ||
                notes != initialNotes ||
                currentPage != initialCurrentPage ||
                privacy != initialPrivacy
    }

    private fun snapshotInitial() {
        initialStatus = status
        initialRating = rating
        initialNotes = notes
        initialCurrentPage = currentPage
        initialPrivacy = privacy
    }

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

                // după ce salvează cu succes -> ieșim din edit mode
                editMode = false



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
                coverUrl = book.coverUrl ?: ""
                status = userBook.userBooks.status
                rating = userBook.userBooks.rating ?: 1
                notes = userBook.userBooks.notes ?: ""
                currentPage = userBook.userBooks.currentPage ?: 1
                privacy = userBook.userBooks.privacy ?: ""
                snapshotInitial()
                editMode = false


                Log.d("BookDetailsViewModel", "loadBookDetails: ${userBook.userBooks.status}")
                Log.d("BookDetailsViewModel", "loadBookDetails: ${userBook.userBooks.rating}")
                Log.d("BookDetailsViewModel", "loadBookDetails: ${userBook.userBooks.notes}")
                Log.d("BookDetailsViewModel", "loadBookDetails: ${userBook.userBooks.currentPage}")

            } catch (e: Exception) {
                Log.d("BookDetailsViewModel", "Error: ${e.message} ${e.cause}")
                _state.value = BookDetailsState(errorMessage = e.message)
            }
        }
    }
    fun clearSuccessMessage() {
        _state.update { it.copy(successMessage = null) }
    }

    fun clearErrorMessage() {
        _state.update { it.copy(errorMessage = null) }
    }
}

data class BookDetailsState(
    val successMessage: String? = null,
    val errorMessage: String? = null
)