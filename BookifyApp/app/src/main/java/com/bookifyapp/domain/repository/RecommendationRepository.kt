package com.bookifyapp.domain.repository

import com.bookifyapp.domain.model.RecommendedBook
import com.bookifyapp.domain.model.TopRatedBook

interface RecommendationRepository {
    suspend fun getWeeklyRecommendations(
        groupId: Int? = null,
        limit: Int = 10
    ): List<RecommendedBook>

    suspend fun getTopRatedBooks(
        limit: Int = 10
    ): List<TopRatedBook>
}
