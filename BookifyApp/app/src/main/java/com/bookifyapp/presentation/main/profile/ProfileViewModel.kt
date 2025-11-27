//package com.bookifyapp.presentation.main.profile
//
//import androidx.compose.runtime.getValue
//import androidx.compose.runtime.mutableStateOf
//import androidx.compose.runtime.setValue
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.viewModelScope
//import com.bookifyapp.data.local.UserPreferences
//import com.bookifyapp.domain.model.Book
//import dagger.hilt.android.lifecycle.HiltViewModel
//import javax.inject.Inject
//import com.google.firebase.auth.FirebaseAuth
//import kotlinx.coroutines.launch
//
//@HiltViewModel
//class ProfileViewModel @Inject constructor(
//    private val userPrefs: UserPreferences
//) : ViewModel() {
//
//    var sqlUserId by mutableStateOf<Int?>(null)
//        private set
//
//    init {
//        viewModelScope.launch {
//            userPrefs.sqlUserIdFlow.collect {
//                sqlUserId = it
//            }
//        }
//    }
//
//    val email: String? = FirebaseAuth.getInstance().currentUser?.email
//    var books by mutableStateOf(
//        listOf(
//            Book(
//                authorName = listOf("Ion Creanga"),
//                key = "cheia1",
//                title = "Amintiri din copilarie"
//            ),
//            Book(
//                authorName = listOf("Liviu Rebreanu"),
//                key = "cheia2",
//                title = "Ion"
//            )
//        )
//    )
//        private set
//
//    fun addBook(book: Book) {
//        books += book
//    }
//
//}

package com.bookifyapp.presentation.main.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookifyapp.data.local.UserPreferences
import com.bookifyapp.data.remote.BackendApi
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

    var books by mutableStateOf<List<Book>>(emptyList())
        private set

    init {
        viewModelScope.launch {

            // 1. Afișează email-ul din Firebase
            email = FirebaseAuth.getInstance().currentUser?.email ?: ""

            // 2. Așteaptă sqlUserId
            val id = userPrefs.sqlUserIdFlow.first()
            sqlUserId = id

            // 3. Dacă avem user → încărcăm cărțile din SQL
            if (id != null) {
                loadUserBooks(id)
            }
        }
    }

    private suspend fun loadUserBooks(userId: Int) {
        try {
            val response = backendApi.getUserBooks(userId)

            books = response.map { item ->
                Book(
                    title = item.title ?: "",
                    authorName = listOf(item.author ?: "Unknown"),
                    key = item.bookId.toString() // nu avem key, folosim id
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Funcție de UI instant (nu afectează backend)
    fun addBook(book: Book) {
        books = books + book
    }
    fun refreshBooks() {
        viewModelScope.launch {
            sqlUserId?.let { loadUserBooks(it) }
        }
    }

}
