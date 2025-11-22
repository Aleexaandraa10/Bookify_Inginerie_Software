package com.bookifyapp.presentation.main.profile.addBook

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bookifyapp.common.Resource
import com.bookifyapp.domain.use_case.SearchBooksToAddUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

@HiltViewModel
class BookAddingViewModel @Inject constructor(
    private val searchBooksToAddUseCase: SearchBooksToAddUseCase
): ViewModel() {
    var title by mutableStateOf("")
        private set

    var authorName by  mutableStateOf("")
        private set

    var booksState by mutableStateOf(BookListState())
        private set

    fun onTitleChange(newTitle: String) {
        title = newTitle
    }

    fun onAuthorNameChange(newAuthorName: String) {
        authorName = newAuthorName
    }

    fun searchBooksToAdd() {
        searchBooksToAddUseCase(
            title = title,
            authorName = authorName
        ).onEach { result->
            booksState = when(result) {
                is Resource.Success -> {
                    Log.d("TAG", "searchBooksToAdd: ${result.data}")
                    BookListState(books = result.data ?: emptyList())
                }
                is Resource.Error -> BookListState(error = result.message ?: "Error")
                is Resource.Loading -> BookListState(isLoading = true)
            }
        }.launchIn(viewModelScope)
    }
}