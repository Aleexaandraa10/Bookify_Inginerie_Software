package com.bookifyapp.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookifyapp.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val repo: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterState())
    val state: StateFlow<RegisterState> = _state

    fun register(
        email: String,
        password: String,
        username: String,
        age: Int?,
        country: String,
        bio: String,
        photoUrl: String?
    ) {
        _state.value = RegisterState(isLoading = true)

        viewModelScope.launch {

            val result = repo.register(
                email = email,
                password = password,
                username = username,
                age = age,
                country = country,
                bio = bio,
                photoUrl = photoUrl
            )

            result.onSuccess {
                _state.value = RegisterState(
                    isLoading = false,
                    success = true
                )
            }.onFailure { exception ->
                _state.value = RegisterState(
                    isLoading = false,
                    success = false,
                    error = exception.message ?: "Unknown error"
                )
            }
        }
    }
}


