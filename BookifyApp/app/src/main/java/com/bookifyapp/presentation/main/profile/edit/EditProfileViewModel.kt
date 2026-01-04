package com.bookifyapp.presentation.main.profile.edit

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookifyapp.data.local.UserPreferences
import com.bookifyapp.data.remote.BackendApi
import com.bookifyapp.data.remote.UpdateUserRequest
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val userPrefs: UserPreferences,
    private val backendApi: BackendApi
) : ViewModel() {

    var username by mutableStateOf("")
    var bio by mutableStateOf("")
    var country by mutableStateOf("")
    var photoUrl by mutableStateOf("")

    private val _state = MutableStateFlow(EditProfileState())
    val state: StateFlow<EditProfileState> = _state

    init {
        viewModelScope.launch {
            val userId = userPrefs.sqlUserIdFlow.first() ?: return@launch
            val user = backendApi.getUser(userId)

            username = user.username ?: ""
            bio = user.bio ?: ""
            country = user.country ?: ""
            photoUrl = user.photoUrl ?: ""
        }
    }

    fun onUsernameChange(value: String) { username = value }
    fun onBioChange(value: String) { bio = value }
    fun onCountryChange(value: String) { country = value }

    fun onPhotoUrlChange(value: String) { photoUrl = value }

    fun saveChanges() {
        viewModelScope.launch {
            try {
                val userId = userPrefs.sqlUserIdFlow.first()!!

                val resp = backendApi.updateUser(
                    userId,
                    //UpdateUserRequest(username, bio, country, null)
                    //Mai sus se pierde photoUrl-ul
                    UpdateUserRequest(username, bio, country, photoUrl)
                )

                _state.value = EditProfileState(successMessage = resp.message)

            } catch (e: Exception) {
                _state.value = EditProfileState(errorMessage = e.message)
            }
        }
    }
}

data class EditProfileState(
    val successMessage: String? = null,
    val errorMessage: String? = null
)
