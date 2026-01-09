package com.bookifyapp.data.remote.dto.userbooks

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class PublicBookDto(
    val bookId: Int,
    val title: String,
    val author: String?,
    val status: String
)