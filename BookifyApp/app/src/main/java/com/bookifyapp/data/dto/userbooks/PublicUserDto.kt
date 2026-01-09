package com.bookifyapp.data.dto.userbooks

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class PublicUserDto(
    val id: Int,
    val username: String?,
    val email: String?,
    val bio: String?,
    val country: String?,
    val photoUrl: String?
)