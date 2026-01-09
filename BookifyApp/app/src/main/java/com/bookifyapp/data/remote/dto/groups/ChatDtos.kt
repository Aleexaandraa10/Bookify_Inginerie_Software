package com.bookifyapp.data.remote.dto.groups

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// Rezultat cautare
@JsonClass(generateAdapter = true)
data class GroupSearchDto(
    @param:Json(name = "GroupId") val groupId: Int,
    @param:Json(name = "GroupName") val groupName: String,
    @param:Json(name = "Topic") val topic: String?,
    @param:Json(name = "RequestStatus") val requestStatus: String?
)

// Cerere trimisa catre server pt Join
@JsonClass(generateAdapter = true)
data class JoinGroupRequest(
    @param:Json(name = "groupId") val groupId: Int,
    @param:Json(name = "userId") val userId: Int
)

// Item pentru lista Adminului (Cine vrea sa intre)
@JsonClass(generateAdapter = true)
data class GroupRequestDto(
    @param:Json(name = "RequestId") val requestId: Int,
    @param:Json(name = "UserId") val userId: Int,
    @param:Json(name = "Username") val username: String
)

// Adminul decide (Approve/Reject)
@JsonClass(generateAdapter = true)
data class HandleRequestDto(
    @param:Json(name = "requestId") val requestId: Int,
    @param:Json(name = "status") val status: String,
    @param:Json(name = "groupId") val groupId: Int,
    @param:Json(name = "userId") val userId: Int
)



@JsonClass(generateAdapter = true)
data class GroupMemberDto(
    @param:Json(name = "UserId") val userId: Int,
    @param:Json(name = "Email") val email: String,
    @param:Json(name = "Username") val username: String?
)

@JsonClass(generateAdapter = true)
data class LeaveGroupRequest(
    @param:Json(name = "groupId") val groupId: Int,
    @param:Json(name = "userId") val userId: Int
)

@JsonClass(generateAdapter = true)
data class RemoveMemberRequest(
    @param:Json(name = "groupId") val groupId: Int,
    @param:Json(name = "userIdToRemove") val userIdToRemove: Int
)