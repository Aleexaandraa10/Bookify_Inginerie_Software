package com.bookifyapp.presentation.library

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookifyapp.common.UserPreferences
import com.bookifyapp.data.remote.BackendApi
import com.bookifyapp.data.remote.UserBookItem
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val userPrefs: UserPreferences,
    private val backendApi: BackendApi
) : ViewModel() {

    var sqlUserId by mutableStateOf<Int?>(null)
        private set

    var userBookItems by mutableStateOf<List<UserBookItem>>(emptyList())
        private set

    var selectedFilter by mutableStateOf("All")
        private set

    var expanded by mutableStateOf(false)

    val filteredBooks: List<UserBookItem>
        get() = when (selectedFilter) {
            "To read" -> userBookItems.filter { it.status == "To read" }
            "In Progress" -> userBookItems.filter { it.status == "In Progress" }
            "Read" -> userBookItems.filter { it.status == "Read" }
            else -> userBookItems
        }

    init {
        viewModelScope.launch {
            sqlUserId = userPrefs.sqlUserIdFlow.first()
            sqlUserId?.let { loadUserBooks(it) }
        }
    }

    private suspend fun loadUserBooks(userId: Int) {
        try {
            userBookItems = backendApi.getUserBooks(userId)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun refreshBooks() {
        viewModelScope.launch {
            sqlUserId?.let { loadUserBooks(it) }
        }
    }

    fun updateFilter(newFilter: String) {
        selectedFilter = newFilter
        expanded = false
    }
}
