package com.bookifyapp.presentation.home

import com.bookifyapp.domain.model.RecommendedBook
import com.bookifyapp.domain.model.TopRatedBook

data class HomeState(
    val userPhotoUrl: String? = null,
    val userId: Int? = null,
    val recsLoading: Boolean = false,
    val recsError: String? = null,
    val weeklyRecommendations: List<RecommendedBook> = emptyList(),

    val topRatedLoading: Boolean = false,
    val topRatedError: String? = null,
    val topRatedBooks: List<TopRatedBook> = emptyList(),

    val snackbarMessage: String? = null
)
