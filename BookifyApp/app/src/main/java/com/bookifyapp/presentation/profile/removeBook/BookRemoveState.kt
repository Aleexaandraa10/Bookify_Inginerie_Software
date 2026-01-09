package com.bookifyapp.presentation.profile.removeBook

data class BookRemoveState(
    val isLoading: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)
