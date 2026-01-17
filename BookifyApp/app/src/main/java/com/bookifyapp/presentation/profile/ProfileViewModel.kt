package com.bookifyapp.presentation.profile

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookifyapp.common.UserPreferences
import com.bookifyapp.data.dto.groups.toGroup
import com.bookifyapp.data.remote.BackendApi
import com.bookifyapp.data.remote.UserBookItem
import com.bookifyapp.domain.model.Group
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPrefs: UserPreferences,
    private val backendApi: BackendApi
) : ViewModel() {

    var email by mutableStateOf("")
        private set

    var username by mutableStateOf("")
        private set

    var bio by mutableStateOf("")
        private set

    var country by mutableStateOf("")
        private set

    var photoUrl by mutableStateOf("")
        private set

    var userBookItems by mutableStateOf<List<UserBookItem>>(emptyList())
        private set

    var userGroupItems by mutableStateOf<List<Group>>(emptyList())
        private set

    var sqlUserId by mutableStateOf<Int?>(null)
        private set

    init {
        viewModelScope.launch {
            email = FirebaseAuth.getInstance().currentUser?.email.orEmpty()
            sqlUserId = userPrefs.sqlUserIdFlow.first()

            sqlUserId?.let {
                loadUserProfile(it)
                loadUserBooks(it)
                loadUserGroups(it)}
        }
    }

    private suspend fun loadUserProfile(userId: Int) {
        try {
            val user = backendApi.getUser(userId)
            username = user.username.orEmpty()
            bio = user.bio.orEmpty()
            country = user.country.orEmpty()
            photoUrl = user.photoUrl.orEmpty()

        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    private suspend fun loadUserBooks(userId: Int) {
        try {
            userBookItems = backendApi.getUserBooks(userId)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend fun loadUserGroups(userId: Int) {
        try {
            val dtos = backendApi.getUserGroups(userId)
            userGroupItems = dtos.map { it.toGroup() }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun refreshBooksAndGroups() {
        viewModelScope.launch {
            sqlUserId?.let {
                loadUserBooks(it)
                loadUserGroups(it)
            }
        }
    }

    fun refreshProfile() {
        viewModelScope.launch {
            sqlUserId?.let { loadUserProfile(it) }
        }
    }
}
