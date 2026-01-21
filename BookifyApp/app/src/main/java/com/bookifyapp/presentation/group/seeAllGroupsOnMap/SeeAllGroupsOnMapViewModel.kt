package com.bookifyapp.presentation.group.seeAllGroupsOnMap

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.google.android.gms.maps.model.LatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SeeAllGroupsOnMapViewModel @Inject constructor(

): ViewModel() {


    var selectedLatLng by mutableStateOf<LatLng?>(null)

    val locations = listOf(
        GroupLocation("Group 1", LatLng(44.4268, 26.1025)),
        GroupLocation("Group 2", LatLng(44.4268, 25.0)),
        GroupLocation("Group 3", LatLng(44.4268, 24.0)),
    )

    fun onMarkerClick(groupLocation: GroupLocation){
        selectedLatLng = groupLocation.location
    }

}


data class GroupLocation(
    val name: String,
    val location: LatLng
)