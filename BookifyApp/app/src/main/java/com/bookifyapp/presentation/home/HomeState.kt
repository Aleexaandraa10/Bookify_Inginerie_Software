package com.bookifyapp.presentation.home

import com.bookifyapp.domain.model.RecommendedBook

data class HomeState(
    val userPhotoUrl: String? = null,

    val recsLoading: Boolean = false,
    val recsError: String? = null,
    val weeklyRecommendations: List<RecommendedBook> = emptyList(),

    val snackbarMessage: String? = null
)
