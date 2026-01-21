package com.bookifyapp.domain.repository

import com.bookifyapp.presentation.group.seeAllGroupsOnMap.GroupLocation

interface GroupRepository {

    suspend fun getAllGroupsLocations(): List<GroupLocation>

    suspend fun updateGroupLocation(groupId: Int, userId: Int, latitude: Double, longitude: Double): String

}