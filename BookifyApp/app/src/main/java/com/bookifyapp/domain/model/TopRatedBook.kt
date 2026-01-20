package com.bookifyapp.domain.model

import com.bookifyapp.data.dto.recommendations.TopRatedBookDto

data class TopRatedBook(
    val bookId: Int,
    val openLibraryId: String?,
    val title: String,
    val author: String?,
    val coverUrl: String?,
    val publishedYear: Int?,
    val language: String?,
    val score: Double,
    val isInMyLibrary: Boolean,
    val reason: String,
)


fun TopRatedBookDto.toUi(): TopRatedBook {
    return TopRatedBook(
        bookId = bookId,
        openLibraryId = openLibraryId,
        title = title,
        author = author,
        coverUrl = coverUrl,
        publishedYear = publishedYear,
        language = language,
        score = score,
        isInMyLibrary = isInMyLibrary,
        reason = reason,
    )
}