package com.bookifyapp.domain.usecase

import com.bookifyapp.domain.repository.GroupRepository
import com.bookifyapp.presentation.group.seeAllGroupsOnMap.GroupLocation
import javax.inject.Inject

class GetAllGroupsLocations @Inject constructor(
    private val repository: GroupRepository
) {
    suspend operator fun invoke(): List<GroupLocation> {
        return repository.getAllGroupsLocations()
    }
}