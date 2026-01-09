package com.bookifyapp.presentation.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookifyapp.common.UserPreferences
import com.bookifyapp.data.remote.BackendApi
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val backendApi: BackendApi,
    private val userPrefs: UserPreferences
) : ViewModel() {

    var userPhotoUrl by mutableStateOf<String?>(null)
        private set

    init {
        refreshUser()
    }

    fun refreshUser() {
        viewModelScope.launch {
            try {
                val userId = userPrefs.sqlUserIdFlow.first()
                if (userId != null) {
                    val userResponse = backendApi.getUser(userId)
                    userPhotoUrl = userResponse.photoUrl
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}