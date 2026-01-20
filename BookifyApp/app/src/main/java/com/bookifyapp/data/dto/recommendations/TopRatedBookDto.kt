package com.bookifyapp.data.dto.recommendations

data class TopRatedBookDto(
    val bookId: Int,
    val openLibraryId: String?,
    val title: String,
    val author: String?,
    val coverUrl: String?,
    val publishedYear: Int?,
    val language: String?,
    val score: Double,
    val isInMyLibrary: Boolean,
    val reason: String
)