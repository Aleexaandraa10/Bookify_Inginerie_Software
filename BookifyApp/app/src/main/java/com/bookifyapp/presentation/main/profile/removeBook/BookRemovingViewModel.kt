package com.bookifyapp.presentation.main.profile.removeBook

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookifyapp.data.local.UserPreferences
import com.bookifyapp.data.remote.BackendApi
import com.bookifyapp.data.remote.RemoveBookFromUserRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookRemovingViewModel @Inject constructor(
    private val backendApi: BackendApi,
    private val userPrefs: UserPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(BookRemoveState())
    val state: StateFlow<BookRemoveState> = _state

    fun removeBook(bookId: Int) {
        viewModelScope.launch {
            try {
                // loading ON
                _state.value = _state.value.copy(isLoading = true)

                // 1. luăm userId din DataStore
                val userId = userPrefs.sqlUserIdFlow.first()
                    ?: throw Exception("User not logged in")

                // 2. apelăm backend-ul
                val response = backendApi.removeBookFromUser(
                    RemoveBookFromUserRequest(
                        userId = userId,
                        bookId = bookId
                    )
                )

                // 3. succes
                _state.value = BookRemoveState(
                    isLoading = false,
                    successMessage = response.message
                )

            } catch (e: Exception) {
                // 4. eroare
                _state.value = BookRemoveState(
                    isLoading = false,
                    errorMessage = e.message ?: "Unknown error"
                )
            }
        }
    }
}