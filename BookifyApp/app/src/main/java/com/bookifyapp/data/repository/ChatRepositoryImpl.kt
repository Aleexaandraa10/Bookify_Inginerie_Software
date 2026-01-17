package com.bookifyapp.data.repository

import android.util.Log
import com.bookifyapp.data.remote.BackendApi
import com.bookifyapp.data.remote.CreateGroupRequest
import com.bookifyapp.data.remote.SendMessageRequest
import com.bookifyapp.data.dto.groups.GroupMemberDto
import com.bookifyapp.data.dto.groups.GroupRequestDto
import com.bookifyapp.data.dto.groups.GroupSearchDto
import com.bookifyapp.data.dto.groups.HandleRequestDto
import com.bookifyapp.data.dto.groups.JoinGroupRequest
import com.bookifyapp.data.dto.groups.LeaveGroupRequest
import com.bookifyapp.data.dto.groups.RemoveMemberRequest
import com.bookifyapp.data.dto.groups.toGroup
import com.bookifyapp.data.dto.groups.toMessage
import com.bookifyapp.domain.model.Group
import com.bookifyapp.domain.model.Message
import com.bookifyapp.domain.repository.ChatRepository
import javax.inject.Inject

class ChatRepositoryImpl @Inject constructor(
    private val api: BackendApi
) : ChatRepository {

    override suspend fun createGroup(name: String, topic: String, adminId: Int): Boolean {
        return try {
            val request = CreateGroupRequest(name, topic, adminId)
            val response = api.createGroup(request)
            // Daca serverul nu da eroare, consideram succes
            true
        } catch (e: Exception) {
            Log.e("ChatRepo", "Error createGroup", e)
            false
        }
    }

    override suspend fun getUserGroups(userId: Int): List<Group> {
        return try {
            val dtos = api.getUserGroups(userId)
            // Mapam din DTO in Model curat
            dtos.map { it.toGroup() }
        } catch (e: Exception) {
            Log.e("ChatRepo", "Error getUserGroups", e)
            emptyList()
        }
    }

    override suspend fun sendMessage(groupId: Int, userId: Int, content: String): Boolean {
        return try {
            val request = SendMessageRequest(groupId, userId, content)
            api.sendMessage(request)
            true
        } catch (e: Exception) {
            Log.e("ChatRepo", "Error sendMessage", e)
            false
        }
    }

    override suspend fun deleteMessage(messageId: Int): Boolean {
        return try {
            api.deleteMessage(messageId)
            true
        } catch (e: Exception) {
            Log.e("ChatRepo", "Error deleteMessage", e)
            false
        }
    }


    override suspend fun getMessages(groupId: Int): List<Message> {
        return try {
            val dtos = api.getMessages(groupId)
            // Mapam din DTO in Model curat
            dtos.map { it.toMessage() }
        } catch (e: Exception) {
            Log.e("ChatRepo", "Eroare getMessages", e)
            emptyList()
        }
    }

    override suspend fun searchGroups(query: String, userId: Int): List<GroupSearchDto> {
        return try { api.searchGroups(query, userId) } catch (e: Exception) { emptyList() }
    }

    override suspend fun joinGroup(groupId: Int, userId: Int): Boolean {
        return try { api.joinGroup(JoinGroupRequest(groupId, userId)); true } catch (e: Exception) { false }
    }

    override suspend fun getGroupRequests(groupId: Int): List<GroupRequestDto> {
        return try { api.getGroupRequests(groupId) } catch (e: Exception) { emptyList() }
    }

    override suspend fun handleRequest(requestId: Int, status: String, groupId: Int, requesterId: Int): Boolean {
        return try {
            api.handleRequest(HandleRequestDto(requestId, status, groupId, requesterId))
            true
        } catch (e: Exception) { false }
    }


    override suspend fun getGroupMembers(groupId: Int): List<GroupMemberDto> {
        return try { api.getGroupMembers(groupId) } catch (e: Exception) { emptyList() }
    }

    override suspend fun leaveGroup(groupId: Int, userId: Int): Boolean {
        return try { api.leaveGroup(LeaveGroupRequest(groupId, userId)); true } catch (e: Exception) { false }
    }

    override suspend fun removeMember(groupId: Int, userIdToRemove: Int): Boolean {
        return try { api.removeMember(RemoveMemberRequest(groupId, userIdToRemove)); true } catch (e: Exception) { false }
    }

    override suspend fun deleteGroup(groupId: Int): Boolean {
        return try { api.deleteGroup(groupId); true } catch (e: Exception) { false }
    }
}