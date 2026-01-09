package com.bookifyapp.data.dto.recommendations


data class WeeklyRecommendationsResponseDto(
    val generatedAt: String,
    val groupId: Int?,
    val items: List<RecommendedBookDto>
)
