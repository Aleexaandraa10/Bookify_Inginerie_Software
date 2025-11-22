package com.bookifyapp.data.repository

import com.bookifyapp.data.remote.OpenLibraryApi
import com.bookifyapp.domain.repository.OpenLibraryRepository
import com.bookifyapp.data.remote.dto.BookDto
import jakarta.inject.Inject

class OpenLibraryRepositoryImpl @Inject constructor(
    private val api: OpenLibraryApi
): OpenLibraryRepository {
    override suspend fun searchBooks(title: String, authorName: String): List<BookDto> {
        return api.searchBooks(title = title, authorName = authorName).docs
    }
}