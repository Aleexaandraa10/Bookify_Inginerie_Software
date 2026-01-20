package com.bookifyapp.data.dto.recommendations

data class TopRatedBooksResponseDto(
    val generatedAt: String,
    val items: List<TopRatedBookDto>
)