package com.bookifyapp.domain.usecase

import com.bookifyapp.domain.repository.GroupRepository
import javax.inject.Inject

class UpdateGroupLocationUseCase @Inject constructor(
    private val repository: GroupRepository
) {
    suspend operator fun invoke(groupId: Int, userId: Int, latitude: Double, longitude: Double): String {
        return repository.updateGroupLocation(groupId, userId, latitude, longitude)
    }
}