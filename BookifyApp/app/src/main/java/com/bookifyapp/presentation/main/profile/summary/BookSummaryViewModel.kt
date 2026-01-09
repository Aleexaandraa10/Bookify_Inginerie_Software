package com.bookifyapp.presentation.main.profile.summary

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookifyapp.data.remote.BackendApi
import com.bookifyapp.data.remote.dto.SummaryRequestDto
import com.bookifyapp.domain.repository.OpenLibraryRepository
import com.bookifyapp.domain.use_case.GenerateBookSummaryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BookSummaryViewModel @Inject constructor(
    private val backendApi: BackendApi,
    private val generateBookSummaryUseCase: GenerateBookSummaryUseCase
) : ViewModel() {

    var loading by mutableStateOf(false)
        private set

    var summaryText by mutableStateOf<String?>(null)
        private set

    var error by mutableStateOf<String?>(null)
        private set

    var title by mutableStateOf("")
        private set

    var author by mutableStateOf("")
        private set

    fun loadSummary(bookId: Int) {
        if (loading || summaryText != null) return

        loading = true
        error = null
        summaryText = null

        viewModelScope.launch {
            try {
                // 1) Ia cartea din DB (title/author)
                val book = backendApi.getBook(bookId)
                title = (book.title ?: "").trim()
                author = (book.author ?: "").trim()

                if (title.isBlank()) {
                    error = "Missing book title."
                    loading = false
                    return@launch
                }

                // 2) Generează summary (OpenLibrary + AI backend)
                generateBookSummaryUseCase(title, author).collect { res ->
                    when (res) {
                        is com.bookifyapp.common.Resource.Loading -> {
                            loading = true
                        }
                        is com.bookifyapp.common.Resource.Success -> {
                            loading = false
                            summaryText = res.data
                        }
                        is com.bookifyapp.common.Resource.Error -> {
                            loading = false
                            error = res.message ?: "Failed to generate summary."
                        }
                    }
                }

            } catch (e: Exception) {
                e.printStackTrace()
                loading = false
                error = e.localizedMessage ?: "Failed to generate summary."
            }
        }
    }
}
