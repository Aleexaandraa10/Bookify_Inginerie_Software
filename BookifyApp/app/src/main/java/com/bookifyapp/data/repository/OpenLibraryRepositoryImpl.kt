package com.bookifyapp.data.repository

import com.bookifyapp.data.remote.OpenLibraryApi
import com.bookifyapp.domain.repository.OpenLibraryRepository
import com.bookifyapp.data.remote.dto.userbooks.BookDto
import com.bookifyapp.data.remote.dto.summary.getDescriptionText
import jakarta.inject.Inject

class OpenLibraryRepositoryImpl @Inject constructor(
    private val api: OpenLibraryApi
): OpenLibraryRepository {
    override suspend fun searchBooks(title: String, authorName: String): List<BookDto> {
        if (title.isBlank() && authorName.isBlank()) return emptyList()
        if (title.isBlank()) return api.searchBooks(null, authorName = authorName).docs
        if (authorName.isBlank()) return api.searchBooks(title = title, null).docs
        return api.searchBooks(title = title, authorName = authorName).docs
    }

    override suspend fun getBookDescription(workKey: String): String? {
        val workId = workKey.substringAfterLast("/") // "/works/OL24156W" -> "OL24156W"
        val details = api.getWorkDetails(workId)
        return details.getDescriptionText()
    }
}