package com.bookifyapp.data.repository

import com.bookifyapp.data.dto.groups.UpdateGroupLocationRequest
import com.bookifyapp.data.dto.groups.toGroupLocation
import com.bookifyapp.data.remote.BackendApi
import com.bookifyapp.domain.model.GroupCoordinates
import com.bookifyapp.domain.repository.GroupRepository
import com.bookifyapp.presentation.group.seeAllGroupsOnMap.GroupLocation
import javax.inject.Inject

class GroupRepositoryImpl @Inject constructor(
    private val api: BackendApi
): GroupRepository {

    override suspend fun getAllGroupsLocations(): List<GroupLocation> {
        return api.getGroupsLocations().map { it.toGroupLocation() }
    }

    override suspend fun getGroupLocation(groupId: Int): GroupCoordinates {
        return api.getGroupLocation(groupId)
    }

    override suspend fun updateGroupLocation(groupId: Int, userId: Int, latitude: Double, longitude: Double): String {
        return api.updateGroupLocation(groupId, UpdateGroupLocationRequest(userId, latitude, longitude)).message
    }

}