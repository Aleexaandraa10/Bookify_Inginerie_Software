package com.bookifyapp.domain.usecase

import com.bookifyapp.domain.model.GroupCoordinates
import com.bookifyapp.domain.repository.GroupRepository
import javax.inject.Inject

class GetGroupLocationUseCase @Inject constructor(
    private val repository: GroupRepository
) {
    suspend operator fun invoke(groupId: Int): GroupCoordinates {
        return repository.getGroupLocation(groupId)
    }
}