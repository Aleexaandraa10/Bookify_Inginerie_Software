package com.bookifyapp.data.repository

import com.bookifyapp.data.remote.BackendApi
import com.bookifyapp.data.remote.dto.summary.SummaryRequestDto
import com.bookifyapp.domain.repository.SummaryRepository
import javax.inject.Inject

class SummaryRepositoryImpl @Inject constructor(
    private val api: BackendApi
) : SummaryRepository {

    override suspend fun generateSummary(title: String, author: String?, text: String): String {
        return api.generateSummary(
            SummaryRequestDto(title = title, author = author, text = text)
        ).summary
    }
}
