package com.bookifyapp.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookifyapp.domain.auth.AuthRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val repo: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow<String?>(null)
    val state: StateFlow<String?> = _state

    fun register(email: String, password: String) {
        viewModelScope.launch {
            val result = repo.register(email, password)

            result.onSuccess {
                _state.value = "success"
            }.onFailure {
                _state.value = it.message ?: "Unknown error"
            }
        }
    }
}
