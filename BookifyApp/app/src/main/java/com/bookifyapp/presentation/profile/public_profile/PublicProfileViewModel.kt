package com.bookifyapp.presentation.profile.public_profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookifyapp.data.remote.AddBookToUserRequest
import com.bookifyapp.data.remote.BackendApi
import com.bookifyapp.data.remote.UpdateBookDetailsRequest
import com.bookifyapp.data.remote.dto.userbooks.PublicBookDto
import com.bookifyapp.data.remote.dto.userbooks.PublicUserDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PublicProfileViewModel @Inject constructor(
    private val backendApi: BackendApi
) : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var user by mutableStateOf<PublicUserDto?>(null)
        private set

    var publicBooks by mutableStateOf<List<PublicBookDto>>(emptyList())
        private set

    var expanded by mutableStateOf(false)
        private set

    var selectedFilter by mutableStateOf("ALL")
        private set

    // My data
    private var myUserId: Int? = null
    private var myBookIds = emptySet<Int>()

    // Dialog state
    var pendingAddBook by mutableStateOf<PublicBookDto?>(null)
        private set

    var toastMessage by mutableStateOf<String?>(null)
        private set

    fun clearToast() {
        toastMessage = null
    }

    fun setCurrentUserId(userId: Int) {
        myUserId = userId
    }

    fun loadPublicProfile(userId: Int) {
        viewModelScope.launch {
            try {
                isLoading = true
                errorMessage = null

                // 1) Load user public profile
                user = backendApi.getPublicUser(userId)

                // 2) Load public books (ALL by default)
                publicBooks = backendApi.getPublicBooks(userId, selectedFilter)

                // 3) Load my library to check duplicates
                myUserId?.let { id ->
                    val myBooks = backendApi.getUserBooks(id)
                    myBookIds = myBooks.mapNotNull { it.bookId }.toSet()
                }

            } catch (e: Exception) {
                e.printStackTrace()
                errorMessage = e.message ?: "Failed to load public profile"
            } finally {
                isLoading = false
            }
        }
    }

    fun loadMyBooks() {
        viewModelScope.launch {
            try {
                myUserId?.let { id ->
                    val myBooks = backendApi.getUserBooks(id)
                    myBookIds = myBooks.mapNotNull { it.bookId }.toSet()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun onPublicBookClick(book: PublicBookDto) {
        if (myUserId == null) {
            toastMessage = "You must be logged in."
            return
        }

        if (myBookIds.contains(book.bookId)) {
            toastMessage = "You already have this book in your library."
            return
        }

        // Show confirm dialog
        pendingAddBook = book
    }

    fun dismissAddDialog() {
        pendingAddBook = null
    }

    fun confirmAddToLibrary() {
        val book = pendingAddBook ?: return
        val userId = myUserId ?: return

        viewModelScope.launch {
            try {
                isLoading = true
                errorMessage = null

                // 1) Add book -> To read
                backendApi.addBookToUser(
                    AddBookToUserRequest(
                        userId = userId,
                        bookId = book.bookId,
                        status = "To read"
                    )
                )

                // 2) Set privacy public (since add endpoint doesn't take privacy)
                backendApi.updateBookDetails(
                    UpdateBookDetailsRequest(
                        userId = userId,
                        bookId = book.bookId,
                        status = "To read",
                        rating = null,
                        notes = null,
                        currentPage = null,
                        privacy = "public"
                    )
                )

                myBookIds = myBookIds + book.bookId
                toastMessage = "Added to your library (To read)."

            } catch (e: Exception) {
                e.printStackTrace()
                errorMessage = e.message ?: "Failed to add book"
            } finally {
                isLoading = false
                pendingAddBook = null
            }
        }
    }

    fun updateFilter(userId: Int, newFilter: String) {
        selectedFilter = newFilter
        expanded = false

        viewModelScope.launch {
            try {
                isLoading = true
                errorMessage = null
                publicBooks = backendApi.getPublicBooks(userId, selectedFilter)
            } catch (e: Exception) {
                e.printStackTrace()
                errorMessage = e.message ?: "Failed to load books"
            } finally {
                isLoading = false
            }
        }
    }

    fun toggleDropdown() {
        expanded = !expanded
    }
}