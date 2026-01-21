package com.bookifyapp.data.dto.groups

import com.bookifyapp.presentation.group.seeAllGroupsOnMap.GroupLocation
import com.google.android.gms.maps.model.LatLng
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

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



// Cerere trimisa catre server pt Update Location
@JsonClass(generateAdapter = true)
data class UpdateGroupLocationRequest(
    @param:Json(name = "userId") val userId: Int,
    @param:Json(name = "latitude") val latitude: Double,
    @param:Json(name = "longitude") val longitude: Double
)