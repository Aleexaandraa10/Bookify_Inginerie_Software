package com.bookifyapp.presentation.main.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.bookifyapp.domain.model.Book
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import com.google.firebase.auth.FirebaseAuth

@HiltViewModel
class ProfileViewModel @Inject constructor() : ViewModel() {
    val email: String? = FirebaseAuth.getInstance().currentUser?.email
    var books by mutableStateOf(
        listOf(
            Book(
                authorName = listOf("Ion Creanga"),
                key = "cheia1",
                title = "Amintiri din copilarie"
            ),
            Book(
                authorName = listOf("Liviu Rebreanu"),
                key = "cheia2",
                title = "Ion"
            )
        )
    )
        private set

    fun addBook(book: Book) {
        books += book
    }

}