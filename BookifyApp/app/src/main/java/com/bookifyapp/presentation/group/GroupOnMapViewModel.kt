package com.bookifyapp.presentation.group

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookifyapp.common.UserPreferences
import com.bookifyapp.domain.usecase.UpdateGroupLocationUseCase
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GroupOnMapViewModel @Inject constructor(
    private val userPrefs: UserPreferences,
    private val updateGroupLocationUseCase: UpdateGroupLocationUseCase,
): ViewModel() {


    var currentUserId by mutableStateOf<Int?>(null)
        private set

    val isInEditMode = MutableStateFlow(false)

    private val _selectedLatLng = MutableStateFlow<LatLng?>(null)
    val selectedLatLng= _selectedLatLng.asStateFlow()




    init {
        viewModelScope.launch {
            try {
                // Asteptam sa citim ID-ul din DataStore
                val id = userPrefs.sqlUserIdFlow.first()
                currentUserId = id

            } catch (e: Exception) {
                Log.e("ChatViewModel", "Error loading user ID", e)
            }
        }
    }




    fun onMapLongClick(latLng: LatLng){
        _selectedLatLng.value = latLng
    }

    fun updateGroupLocation(groupId: Int, latitude: Double, longitude: Double) {
        viewModelScope.launch {

            val currentUserId = currentUserId ?: return@launch

            updateGroupLocationUseCase(groupId, currentUserId, latitude, longitude)
        }
    }

    fun clearSelectedLocation(){
        _selectedLatLng.value = null
    }


}