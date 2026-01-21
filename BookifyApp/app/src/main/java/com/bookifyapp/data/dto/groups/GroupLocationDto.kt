package com.bookifyapp.data.dto.groups

import com.bookifyapp.presentation.group.seeAllGroupsOnMap.GroupLocation
import com.google.android.gms.maps.model.LatLng

data class GroupLocationDto(
    val GroupName: String,
    val Latitude: Double,
    val Longitude: Double
)

fun GroupLocationDto.toGroupLocation(): GroupLocation {
    return GroupLocation(
        name = GroupName,
        location = LatLng(Latitude, Longitude)
    )
}