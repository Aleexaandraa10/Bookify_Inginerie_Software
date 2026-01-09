package com.bookifyapp.data.remote.dto.groups

import com.bookifyapp.domain.model.Message
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class MessageDto(
    @field:Json(name = "MessageId")
    val messageId: Int,

    @field:Json(name = "Content")
    val content: String,

    @field:Json(name = "SenderName")
    val senderName: String? = null,

    @field:Json(name = "UserId")
    val userId: Int,

    @field:Json(name = "SentAt")
    val sentAt: String
)


fun MessageDto.toMessage(): Message {
    return Message(
        id = messageId,
        content = content,
        senderName = senderName ?: "Unknown",
        userId = userId,
        timestamp = sentAt
    )
}