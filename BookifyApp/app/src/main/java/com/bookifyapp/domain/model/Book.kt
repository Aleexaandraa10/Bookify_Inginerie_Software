package com.bookifyapp.domain.model

data class Book(
    val authorName: List<String>,
    val key: String,
    val title: String,
    val coverUrl: String? = null
)
