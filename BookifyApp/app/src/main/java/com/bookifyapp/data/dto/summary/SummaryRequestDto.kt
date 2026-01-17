package com.bookifyapp.data.dto.summary

data class SummaryRequestDto(
    val title: String,
    val author: String? = null,
    val text: String
)