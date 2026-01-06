package com.bookifyapp.domain.model

data class Message(
    val id: Int,
    val content: String,
    val senderName: String,
    val userId: Int,
    val timestamp: String
)