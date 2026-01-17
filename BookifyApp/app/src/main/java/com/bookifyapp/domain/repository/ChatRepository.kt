package com.bookifyapp.domain.repository

import com.bookifyapp.data.dto.groups.GroupMemberDto
import com.bookifyapp.data.dto.groups.GroupRequestDto
import com.bookifyapp.data.dto.groups.GroupSearchDto
import com.bookifyapp.domain.model.Group
import com.bookifyapp.domain.model.Message

interface ChatRepository {

    suspend fun createGroup(name: String, topic: String, adminId: Int): Boolean

    suspend fun getUserGroups(userId: Int): List<Group>

    suspend fun sendMessage(groupId: Int, userId: Int, content: String): Boolean

    suspend fun deleteMessage(messageId: Int): Boolean

    suspend fun getMessages(groupId: Int): List<Message>

    suspend fun searchGroups(query: String, userId: Int): List<GroupSearchDto>
    suspend fun joinGroup(groupId: Int, userId: Int): Boolean
    suspend fun getGroupRequests(groupId: Int): List<GroupRequestDto>
    suspend fun handleRequest(requestId: Int, status: String, groupId: Int, requesterId: Int): Boolean


    suspend fun getGroupMembers(groupId: Int): List<GroupMemberDto>
    suspend fun leaveGroup(groupId: Int, userId: Int): Boolean
    suspend fun removeMember(groupId: Int, userIdToRemove: Int): Boolean

    suspend fun deleteGroup(groupId: Int): Boolean
}