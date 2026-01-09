package com.bookifyapp.data.remote.dto.groups

import com.bookifyapp.domain.model.Group
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GroupDto(
    @field:Json(name = "GroupId")
    val groupId: Int,

    @field:Json(name = "GroupName")
    val groupName: String,

    @field:Json(name = "Topic")
    val topic: String? = null,

    @field:Json(name = "AdminUserId")
    val adminUserId: Int
)


fun GroupDto.toGroup(): Group {
    return Group(
        id = groupId,
        name = groupName,
        topic = topic ?: "No topic",
        adminId = adminUserId
    )
}