package com.bookifyapp.domain.use_case

import com.bookifyapp.common.Resource
import com.bookifyapp.domain.repository.OpenLibraryRepository
import com.bookifyapp.domain.repository.SummaryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

//class GenerateBookSummaryUseCase @Inject constructor(
//    private val openLibraryRepository: OpenLibraryRepository,
//    private val summaryRepository: SummaryRepository
//) {
//    operator fun invoke(title: String, author: String): Flow<Resource<String>> = flow {
//        try {
//            emit(Resource.Loading())
//
//            val results = openLibraryRepository.searchBooks(title = title, authorName = author)
//            val workKey = results.firstOrNull()?.key
//            if (workKey.isNullOrBlank()) {
//                emit(Resource.Error("Couldn't find this book in OpenLibrary."))
//                return@flow
//            }
//
//            val desc = openLibraryRepository.getBookDescription(workKey)?.trim()
//            if (desc.isNullOrBlank()) {
//                emit(Resource.Error("No description available for this book in OpenLibrary."))
//                return@flow
//            }
//
//            val summary = summaryRepository.generateSummary(
//                title = title,
//                author = author,
//                text = desc
//            )
//
//            emit(Resource.Success(summary))
//
//        } catch (e: HttpException) {
//            emit(Resource.Error(e.localizedMessage ?: "HTTP error"))
//        } catch (e: IOException) {
//            emit(Resource.Error("Couldn't reach server. Check your internet connection."))
//        } catch (e: Exception) {
//            emit(Resource.Error(e.localizedMessage ?: "Unexpected error"))
//        }
//    }
//}
import android.util.Log


class GenerateBookSummaryUseCase @Inject constructor(
    private val openLibraryRepository: OpenLibraryRepository,
    private val summaryRepository: SummaryRepository
) {
    operator fun invoke(title: String, author: String): Flow<Resource<String>> = flow {
        try {
            emit(Resource.Loading())
            Log.d("SUMMARY", "OpenLibrary search: title=$title author=$author")

            val results = openLibraryRepository.searchBooks(title = title, authorName = author)
            val workKey = results.firstOrNull()?.key
            Log.d("SUMMARY", "workKey=$workKey")

            if (workKey.isNullOrBlank()) {
                emit(Resource.Error("Couldn't find this book in OpenLibrary."))
                return@flow
            }

            Log.d("SUMMARY", "OpenLibrary getWorkDetails for workKey=$workKey")
            val desc = openLibraryRepository.getBookDescription(workKey)?.trim()
            Log.d("SUMMARY", "desc length=${desc?.length ?: 0}")

            if (desc.isNullOrBlank()) {
                emit(Resource.Error("No description available for this book in OpenLibrary."))
                return@flow
            }

            Log.d("SUMMARY", "Backend AI generate summary")
            val summary = summaryRepository.generateSummary(title, author, desc)

            emit(Resource.Success(summary))

        } catch (e: HttpException) {
            Log.e("SUMMARY", "HTTP ${e.code()} ${e.message()}", e)
            emit(Resource.Error("HTTP ${e.code()}"))
        } catch (e: IOException) {
            Log.e("SUMMARY", "IO ${e.message}", e)
            emit(Resource.Error("Couldn't reach server. Check your internet connection."))
        } catch (e: Exception) {
            Log.e("SUMMARY", "Unexpected ${e.message}", e)
            emit(Resource.Error(e.localizedMessage ?: "Unexpected error"))
        }
    }
}

