package com.bookifyapp.presentation.library.removeBook

data class BookRemoveState(
    val isLoading: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)
