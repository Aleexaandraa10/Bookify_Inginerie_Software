package com.bookifyapp.domain.repository

interface SummaryRepository {
    suspend fun generateSummary(title: String, author: String?, text: String): String
}