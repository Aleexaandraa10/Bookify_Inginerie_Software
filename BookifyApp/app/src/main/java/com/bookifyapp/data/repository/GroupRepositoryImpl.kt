package com.bookifyapp.data.repository

import com.bookifyapp.data.dto.groups.toGroupLocation
import com.bookifyapp.data.remote.BackendApi
import com.bookifyapp.domain.repository.GroupRepository
import com.bookifyapp.presentation.group.seeAllGroupsOnMap.GroupLocation
import javax.inject.Inject

class GroupRepositoryImpl @Inject constructor(
    private val api: BackendApi
): GroupRepository {

    override suspend fun getAllGroupsLocations(): List<GroupLocation> {
        return api.getGroupsLocations().map { it.toGroupLocation() }
    }
}