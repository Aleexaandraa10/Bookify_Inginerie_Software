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
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPrefs: UserPreferences,
    private val backendApi: BackendApi
) : ViewModel() {

    // ---------------- USER INFO ----------------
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

    // ---------------- BOOK LIST ----------------


    var expanded by mutableStateOf(false)

    var userBookItems by mutableStateOf<List<UserBookItem>>(emptyList())
        private set


    init {
        viewModelScope.launch {

            // 1. Email din Firebase
            email = com.google.firebase.auth.FirebaseAuth
                .getInstance()
                .currentUser
                ?.email ?: ""

            // 2. User ID din DataStore
            val id = userPrefs.sqlUserIdFlow.first()
            sqlUserId = id

            if (id != null) {

                // 3. Încărcăm profilul userului
                loadUserProfile(id)

                // 4. Încărcăm lista de cărți
                loadUserBooks(id)
            }
        }
    }


    // ---------------- LOAD USER PROFILE ----------------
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


    // ---------------- LOAD BOOKS ----------------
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

    // Pentru refresh automat
    fun refreshBooks() {
        viewModelScope.launch {
            sqlUserId?.let { loadUserBooks(it) }
        }
    }

    // Pentru refreshul profilului (după edit)
    fun refreshProfile() {
        viewModelScope.launch {
            sqlUserId?.let { loadUserProfile(it) }
        }
    }
}
