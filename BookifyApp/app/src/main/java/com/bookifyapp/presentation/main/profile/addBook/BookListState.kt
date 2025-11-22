package com.bookifyapp.presentation.main.profile.addBook

import com.bookifyapp.domain.model.Book

data class BookListState(
    val isLoading: Boolean = false,
    val books: List<Book> = emptyList(),
    val error: String = ""
)