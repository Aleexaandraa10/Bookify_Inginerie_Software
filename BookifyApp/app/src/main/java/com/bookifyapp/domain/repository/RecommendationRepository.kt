package com.bookifyapp.domain.repository

import com.bookifyapp.domain.model.RecommendedBook

interface RecommendationRepository {
    suspend fun getWeeklyRecommendations(
        groupId: Int? = null,
        limit: Int = 10
    ): List<RecommendedBook>
}
