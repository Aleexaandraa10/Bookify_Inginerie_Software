package com.bookifyapp.data.dto.userbooks

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class PublicBookDto(
    val bookId: Int,
    val title: String,
    val author: String?,
    val coverUrl: String?,
    val status: String
)