package com.bookifyapp.presentation.main.profile

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookifyapp.data.local.UserPreferences
import com.bookifyapp.data.remote.BackendApi
import com.bookifyapp.data.remote.UserBookItem
import com.bookifyapp.domain.use_case.GenerateBookSummaryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPrefs: UserPreferences,
    private val backendApi: BackendApi,
) : ViewModel() {

    var email by mutableStateOf("")
        private set

    var username by mutableStateOf("")
        private set

    var bio by mutableStateOf("")
        private set

    var country by mutableStateOf("")
        private set
    var sqlUserId by mutableStateOf<Int?>(null)
        private set

    var expanded by mutableStateOf(false)

    var userBookItems by mutableStateOf<List<UserBookItem>>(emptyList())
        private set

    var selectedFilter by mutableStateOf("All")

    val filteredBooks: List<UserBookItem>
        get() {
            return when (selectedFilter) {
                "To read" -> userBookItems.filter { it.status == "To read" }
                "In Progress" -> userBookItems.filter { it.status == "In Progress" }
                "Read" -> userBookItems.filter { it.status == "Read" }
                else -> userBookItems
            }
        }

    init {
        viewModelScope.launch {
            email = com.google.firebase.auth.FirebaseAuth
                .getInstance()
                .currentUser
                ?.email ?: ""

            val id = userPrefs.sqlUserIdFlow.first()
            sqlUserId = id

            if (id != null) {
                loadUserProfile(id)
                loadUserBooks(id)
            }
        }
    }

    private suspend fun loadUserProfile(userId: Int) {
        try {
            val user = backendApi.getUser(userId)
            username = user.username ?: ""
            bio = user.bio ?: ""
            country = user.country ?: ""
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun loadUserBooks(userId: Int) {
        try {
            Log.d("ProfileViewModel", "Loading books for user ID: $userId")
            val response = backendApi.getUserBooks(userId)
            userBookItems = response
            Log.d("ProfileViewModel", "Books loaded: ${response.size}")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updateFilter(newFilter: String) {
        selectedFilter = newFilter
        expanded = false
    }

    fun refreshBooks() {
        viewModelScope.launch {
            sqlUserId?.let { loadUserBooks(it) }
        }
    }

    fun refreshProfile() {
        viewModelScope.launch {
            sqlUserId?.let { loadUserProfile(it) }
        }
    }
}