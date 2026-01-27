package com.bookifyapp.presentation.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookifyapp.common.UserPreferences
import com.bookifyapp.data.remote.BackendApi
import com.bookifyapp.domain.usecase.GetTopRatedBooksUseCase
import com.bookifyapp.domain.usecase.GetWeeklyRecommendationsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val backendApi: BackendApi,
    private val userPrefs: UserPreferences,
    private val getWeeklyRecommendationsUseCase: GetWeeklyRecommendationsUseCase,
    private val getTopRatedBooksUseCase: GetTopRatedBooksUseCase
) : ViewModel() {

    var state by mutableStateOf(HomeState())
        private set

    private val snackbarChannel = Channel<String>(Channel.BUFFERED)
    val snackbarEvents = snackbarChannel.receiveAsFlow()
    private var currentUserId: Int? = null // asa tin minte userul curent


    init {
        viewModelScope.launch {
            userPrefs.sqlUserIdFlow.collect { newUserId ->
                if (currentUserId != newUserId) {
                    currentUserId = newUserId

                    // reset total când se schimbă user-ul
                    state = HomeState(userId = newUserId)

                    if (newUserId != null) {
                        refreshAll()
                    }
                }
            }
        }
    }


    fun refreshAll() {
        refreshUser()
        refreshRecommendations()
        refreshTopRatedBooks()
    }

    fun refreshUser() {
        viewModelScope.launch {
            try {
                val userId = userPrefs.sqlUserIdFlow.first()
                if (userId != null) {
                    val userResponse = backendApi.getUser(userId)
                    state = state.copy(userPhotoUrl = userResponse.photoUrl)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                val msg = when (e) {
                    is retrofit2.HttpException -> "HTTP ${e.code()} ${e.message()}"
                    else -> e.message ?: "Unknown error"
                }
                state = state.copy(recsLoading = false, recsError = msg)
            }

        }
    }

//    fun refreshUser() {
//        userJob?.cancel()
//        val requestUserId = currentUserId
//
//        userJob = viewModelScope.launch {
//            try {
//                val userId = userPrefs.sqlUserIdFlow.first()
//                if (userId != null) {
//                    val userResponse = backendApi.getUser(userId)
//                    if (requestUserId != currentUserId) return@launch
//                    state = state.copy(userPhotoUrl = userResponse.photoUrl)
//                }
//            } catch (e: Exception) {
//                if (requestUserId != currentUserId) return@launch
//                state = state.copy(recsLoading = false, recsError = e.message ?: "Unknown error")
//            }
//        }
//    }

        fun refreshRecommendations(groupId: Int? = null, limit: Int = 5) {
        viewModelScope.launch {
            state = state.copy(recsLoading = true, recsError = null)

            try {
                val items = getWeeklyRecommendationsUseCase(groupId = groupId, limit = limit)
                state = state.copy(
                    recsLoading = false,
                    weeklyRecommendations = items
                )
            } catch (e: Exception) {
                e.printStackTrace()
                state = state.copy(
                    recsLoading = false,
                    recsError = "Failed to load recommendations"
                )
            }
        }
    }
//    fun refreshRecommendations(groupId: Int? = null, limit: Int = 5) {
//        recsJob?.cancel()
//        val requestUserId = currentUserId  // snapshot
//
//        recsJob = viewModelScope.launch {
//            state = state.copy(recsLoading = true, recsError = null)
//            try {
//                val items = getWeeklyRecommendationsUseCase(groupId = groupId, limit = limit)
//
//                // dacă între timp s-a schimbat user-ul, ignoră rezultatul
//                if (requestUserId != currentUserId) return@launch
//
//                state = state.copy(recsLoading = false, weeklyRecommendations = items)
//            } catch (e: Exception) {
//                if (requestUserId != currentUserId) return@launch
//                state = state.copy(recsLoading = false, recsError = "Failed to load recommendations")
//            }
//        }
//    }
    fun onRecommendationAdded(addedBookId: Int) {
        state = state.copy(
            weeklyRecommendations = state.weeklyRecommendations.filterNot { it.bookId == addedBookId }
        )
        snackbarChannel.trySend("Book added successfully")
    }

    fun onRecommendationAddFailed(message: String = "Failed to add the book") {
        snackbarChannel.trySend(message)
    }


    fun refreshTopRatedBooks(limit: Int = 5) {
        viewModelScope.launch {
            state = state.copy(topRatedLoading = true, topRatedError = null)

            try {
                val items = getTopRatedBooksUseCase(limit = limit)
                state = state.copy(
                    topRatedLoading = false,
                    topRatedBooks = items
                )
            } catch (e: Exception) {
                e.printStackTrace()
                state = state.copy(
                    topRatedLoading = false,
                    topRatedError = "Failed to load top-rated books"
                )
            }
        }
    }
//    fun refreshTopRatedBooks(limit: Int = 5) {
//        topJob?.cancel()
//        val requestUserId = currentUserId
//
//        topJob = viewModelScope.launch {
//            state = state.copy(topRatedLoading = true, topRatedError = null)
//            try {
//                val items = getTopRatedBooksUseCase(limit = limit)
//                if (requestUserId != currentUserId) return@launch
//                state = state.copy(topRatedLoading = false, topRatedBooks = items)
//            } catch (e: Exception) {
//                if (requestUserId != currentUserId) return@launch
//                state = state.copy(topRatedLoading = false, topRatedError = "Failed to load top-rated books")
//            }
//        }
//    }


    fun onTopRatedAdded(addedBookId: Int) {
        state = state.copy(
            topRatedBooks = state.topRatedBooks.filterNot { it.bookId == addedBookId }
        )
        snackbarChannel.trySend("Book added successfully")
    }
}
