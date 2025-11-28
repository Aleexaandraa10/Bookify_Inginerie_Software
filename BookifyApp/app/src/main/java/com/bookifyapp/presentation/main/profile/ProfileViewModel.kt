package com.bookifyapp.presentation.main.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookifyapp.data.local.UserPreferences
import com.bookifyapp.data.remote.BackendApi
import com.bookifyapp.data.remote.UserBookItem
import com.bookifyapp.domain.model.Book
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPrefs: UserPreferences,
    private val backendApi: BackendApi
) : ViewModel() {

    var email by mutableStateOf("")
        private set

    var sqlUserId by mutableStateOf<Int?>(null)
        private set

    // LISTA REALĂ DIN BACKEND (CU bookId)
    var userBookItems by mutableStateOf<List<UserBookItem>>(emptyList())
        private set

    // LISTA folosită pentru UI-ul vostru vechi (dacă încă o folosiți)
    var books by mutableStateOf<List<Book>>(emptyList())
        private set

    init {
        viewModelScope.launch {

            // Email-ul
            email = FirebaseAuth.getInstance().currentUser?.email ?: ""

            // sqlUserId
            val id = userPrefs.sqlUserIdFlow.first()
            sqlUserId = id

            if (id != null) {
                loadUserBooks(id)
            }
        }
    }

    private suspend fun loadUserBooks(userId: Int) {
        try {
            val response = backendApi.getUserBooks(userId)

            // stocăm lista COMPLETĂ, cu ID-uri
            userBookItems = response

            // 🟦 conversia veche în Book rămâne pentru UI vechi
            books = response.map { item ->
                Book(
                    title = item.title ?: "",
                    authorName = listOf(item.author ?: "Unknown"),
                    key = item.bookId.toString()
                )
            }

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun refreshBooks() {
        viewModelScope.launch {
            sqlUserId?.let { loadUserBooks(it) }
        }
    }

}

