package com.bookifyapp.domain.model

import com.bookifyapp.data.dto.recommendations.RecommendedBookDto

data class RecommendedBook(
    val bookId: Int,
    val openLibraryId: String?,
    val title: String,
    val author: String?,
    val coverUrl: String?,
    val publishedYear: Int?,
    val language: String?,
    val score: Double,
    val reason: String,
    val sourceUserId: Int?,
    val sourceUsername: String?
)

fun RecommendedBookDto.toUi(): RecommendedBook {
    return RecommendedBook(
        bookId = bookId,
        openLibraryId = openLibraryId,
        title = title,
        author = author,
        coverUrl = coverUrl,
        publishedYear = publishedYear,
        language = language,
        score = score,
        reason = reason,
        sourceUserId = sourceUserId,
        sourceUsername = sourceUsername
    )
}