package com.bookifyapp.domain.model

data class Group(
    val id: Int,
    val name: String,
    val topic: String,
    val adminId: Int
)