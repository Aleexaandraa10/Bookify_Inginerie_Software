package com.bookifyapp.data.remote.dto

data class SummaryRequestDto(
    val title: String,
    val author: String? = null,
    val text: String
)
