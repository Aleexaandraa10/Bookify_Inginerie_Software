package com.bookifyapp.domain.repository

import com.bookifyapp.data.remote.dto.BookDto

interface OpenLibraryRepository {
    suspend fun searchBooks(title: String, authorName: String): List<BookDto>
    suspend fun getBookDescription(workKey: String): String?
}