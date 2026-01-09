package com.bookifyapp.data.remote.dto.recommendations

import com.squareup.moshi.Json

data class RecommendedBookDto(
    @Json(name = "bookId")
    val bookId: Int,

    @Json(name = "openLibraryId")
    val openLibraryId: String?,

    @Json(name = "title")
    val title: String,

    @Json(name = "author")
    val author: String?,

    @Json(name = "coverUrl")
    val coverUrl: String?,

    @Json(name = "publishedYear")
    val publishedYear: Int?,

    @Json(name = "language")
    val language: String?,

    @Json(name = "score")
    val score: Double,

    @Json(name = "reason")
    val reason: String
)