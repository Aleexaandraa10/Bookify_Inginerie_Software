package com.bookifyapp.domain.usecase

import com.bookifyapp.domain.model.TopRatedBook
import com.bookifyapp.domain.repository.RecommendationRepository
import javax.inject.Inject

class GetTopRatedBooksUseCase @Inject constructor(
    private val repository: RecommendationRepository
) {
    suspend operator fun invoke(
        limit: Int = 10
    ): List<TopRatedBook> {
        return repository.getTopRatedBooks(limit = limit)
    }
}