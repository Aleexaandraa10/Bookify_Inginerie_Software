package com.bookifyapp.presentation.group

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bookifyapp.common.UserPreferences // Asigura-te ca ai acest import
import com.bookifyapp.data.dto.groups.GroupMemberDto
import com.bookifyapp.data.dto.groups.GroupRequestDto
import com.bookifyapp.data.dto.groups.GroupSearchDto
import com.bookifyapp.domain.model.Group
import com.bookifyapp.domain.model.Message
import com.bookifyapp.domain.repository.ChatRepository
import com.bookifyapp.domain.usecase.GetGroupLocationUseCase
import com.bookifyapp.domain.usecase.UpdateGroupLocationUseCase
import com.bookifyapp.presentation.group.seeAllGroupsOnMap.GroupLocation
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val repository: ChatRepository,
    private val userPrefs: UserPreferences,
    private val updateGroupLocationUseCase: UpdateGroupLocationUseCase,
    private val groupLocationUseCase: GetGroupLocationUseCase
) : ViewModel() {

    // Tinem minte ID-ul userului curent aici
    var currentUserId by mutableStateOf<Int?>(null)
        private set

    private val _myGroups = MutableStateFlow<List<Group>>(emptyList())
    val myGroups = _myGroups.asStateFlow()


    private val _groupLocation = MutableStateFlow<LatLng?>(LatLng(45.4, 22.0))
    val groupLocation = _groupLocation.asStateFlow()


    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages = _messages.asStateFlow()

    private val _updateGroupLocationMessage = MutableStateFlow<String?>(null)
    val updateGroupLocationMessage = _updateGroupLocationMessage

    init {
        viewModelScope.launch {
            try {
                // Asteptam sa citim ID-ul din DataStore
                val id = userPrefs.sqlUserIdFlow.first()
                currentUserId = id

                if (id != null) {
                    loadUserGroups(id)
                }
            } catch (e: Exception) {
                Log.e("ChatViewModel", "Error loading user ID", e)
            }
        }
    }

    // Aceasta functie e privata sau apelata intern, nu mai trebuie apelata din UI neaparat
    fun loadUserGroups(userId: Int) {
        viewModelScope.launch {
            val groups = repository.getUserGroups(userId)
            _myGroups.value = groups
        }
    }

    fun createGroup(name: String, topic: String) {
        val userId = currentUserId ?: return

        viewModelScope.launch {
            val success = repository.createGroup(name, topic, userId)
            if (success) {
                loadUserGroups(userId) // Refresh
            }
        }
    }

    fun loadGroupLocation(groupId: Int){

        Log.d("ChatViewModel", "Loading group location for group ID: $groupId")

        viewModelScope.launch {
            val groupLocation = groupLocationUseCase(groupId)

            if(groupLocation.Latitude != null && groupLocation.Longitude != null){
                _groupLocation.value = LatLng(groupLocation.Latitude, groupLocation.Longitude)
                Log.d("ChatViewModel", "Group location loaded: ${_groupLocation.value}")
            }
            else{
                _groupLocation.value = null
                Log.d("ChatViewModel", "Group location is null")
            }
        }
    }

    fun loadMessages(groupId: Int) {
        viewModelScope.launch {
            val msgs = repository.getMessages(groupId)
            _messages.value = msgs
        }
    }

    fun sendMessage(groupId: Int, content: String) {
        val userId = currentUserId ?: return
        if (content.isBlank()) return

        viewModelScope.launch {
            val success = repository.sendMessage(groupId, userId, content)
            if (success) {
                loadMessages(groupId)
            }
        }
    }

    fun deleteMessage(messageId: Int) {
        viewModelScope.launch {
            val success = repository.deleteMessage(messageId)
            if (success) {
                _messages.update { list -> list.filterNot { it.id == messageId } }
            }
        }
    }


    // --- SEARCH ---
    fun searchGroups(query: String, onResult: (List<GroupSearchDto>) -> Unit) {
        val userId = currentUserId ?: return
        viewModelScope.launch {
            val results = repository.searchGroups(query, userId)
            onResult(results)
        }
    }

    fun joinGroup(groupId: Int) {
        val userId = currentUserId ?: return
        viewModelScope.launch {
            repository.joinGroup(groupId, userId)
        }
    }

    // --- ADMIN ---
    private val _pendingRequests = MutableStateFlow<List<GroupRequestDto>>(emptyList())
    val pendingRequests = _pendingRequests.asStateFlow()


    fun updateGroupLocation(groupId: Int, userId: Int, latitude: Double, longitude: Double) {

        viewModelScope.launch {
           val message =  updateGroupLocationUseCase(groupId, userId, latitude, longitude)

            _updateGroupLocationMessage.value = message
        }

    }





    fun loadGroupRequests(groupId: Int) {
        viewModelScope.launch {
            val reqs = repository.getGroupRequests(groupId)
            _pendingRequests.value = reqs
        }
    }

    fun handleRequest(requestId: Int, isApproved: Boolean, groupId: Int, requesterId: Int) {
        viewModelScope.launch {
            val status = if (isApproved) "Approved" else "Rejected"
            val success = repository.handleRequest(requestId, status, groupId, requesterId)
            if (success) {
                loadGroupRequests(groupId) // Refresh lista
            }
        }
    }


    private val _groupMembers = MutableStateFlow<List<GroupMemberDto>>(emptyList())
    val groupMembers = _groupMembers.asStateFlow()

    fun loadGroupMembers(groupId: Int) {
        viewModelScope.launch {
            val members = repository.getGroupMembers(groupId)
            _groupMembers.value = members
        }
    }

    fun leaveGroup(groupId: Int, onSuccess: () -> Unit) {
        val userId = currentUserId ?: return
        viewModelScope.launch {
            val success = repository.leaveGroup(groupId, userId)
            if (success) {
                loadUserGroups(userId)
                onSuccess()
            }
        }
    }

    fun removeMember(groupId: Int, userIdToRemove: Int) {
        viewModelScope.launch {
            val success = repository.removeMember(groupId, userIdToRemove)
            if (success) {
                loadGroupMembers(groupId) // Refresh lista dupa stergere
            }
        }
    }


    fun deleteGroup(groupId: Int, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val success = repository.deleteGroup(groupId)
            if (success) onSuccess()
        }
    }

    fun refreshGroups() {
        val userId = currentUserId ?: return
        // Reapelam functia care trage datele de pe server
        loadUserGroups(userId)
    }
}