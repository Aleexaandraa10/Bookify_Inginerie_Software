package com.bookifyapp.domain.repository

import com.bookifyapp.domain.model.GroupCoordinates
import com.bookifyapp.presentation.group.seeAllGroupsOnMap.GroupLocation

interface GroupRepository {

    suspend fun getAllGroupsLocations(): List<GroupLocation>

    suspend fun getGroupLocation(groupId: Int): GroupCoordinates

    suspend fun updateGroupLocation(groupId: Int, userId: Int, latitude: Double, longitude: Double): String

}