package com.bookifyapp.domain.repository

import com.bookifyapp.presentation.group.seeAllGroupsOnMap.GroupLocation

interface GroupRepository {

    suspend fun getAllGroupsLocations(): List<GroupLocation>

}