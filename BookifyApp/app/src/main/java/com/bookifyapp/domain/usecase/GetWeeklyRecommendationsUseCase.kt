package com.bookifyapp.domain.usecase

import com.bookifyapp.domain.model.RecommendedBook
import com.bookifyapp.domain.repository.RecommendationRepository
import javax.inject.Inject

class GetWeeklyRecommendationsUseCase @Inject constructor(
    private val repository: RecommendationRepository
) {
    suspend operator fun invoke(
        groupId: Int? = null,
        limit: Int = 10
    ): List<RecommendedBook> {
        return repository.getWeeklyRecommendations(groupId = groupId, limit = limit)
    }
}
