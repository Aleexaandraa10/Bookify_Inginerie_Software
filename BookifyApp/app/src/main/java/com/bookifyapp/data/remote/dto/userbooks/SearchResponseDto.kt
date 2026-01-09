package com.bookifyapp.data.remote.dto.userbooks

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class SearchResponseDto(
    val docs: List<BookDto>,

    @field:Json(name = "documentation_url")
    val documentationUrl: String,

    val numFound: Int,
    val numFoundExact: Boolean,

    @field:Json(name = "num_found")
    val numFoundAlt: Int,

    val offset: Any? = null,
    val q: String,
    val start: Int
)