package com.bookifyapp.presentation.group.seeAllGroupsOnMap

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookifyapp.domain.usecase.GetAllGroupsLocations
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SeeAllGroupsOnMapViewModel @Inject constructor(
    private val getAllGroupsLocations: GetAllGroupsLocations
): ViewModel() {


    var selectedLatLng by mutableStateOf<LatLng?>(null)

    private var _locations = MutableStateFlow<List<GroupLocation>>(emptyList())
    val locations = _locations.asStateFlow()

    fun onMarkerClick(groupLocation: GroupLocation){
        selectedLatLng = groupLocation.location
    }

    init {
        viewModelScope.launch {
            _locations.value =  getAllGroupsLocations()
        }
    }

}


data class GroupLocation(
    val name: String,
    val location: LatLng
)