package com.bookifyapp.domain.use_case

import com.bookifyapp.common.Resource
import com.bookifyapp.domain.model.Book
import com.bookifyapp.domain.repository.OpenLibraryRepository
import com.bookifyapp.data.remote.dto.userbooks.toBook
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class SearchBooksToAddUseCase @Inject constructor(
    private val repository: OpenLibraryRepository
) {
    operator fun invoke(title: String, authorName: String): Flow<Resource<List<Book>>> = flow{
        try{
            emit(Resource.Loading<List<Book>>())

            val books = repository.searchBooks(
                title = title,
                authorName = authorName).map{ it.toBook() }
            emit(Resource.Success<List<Book>>(books))


        }catch (e: HttpException) {
            emit(Resource.Error<List<Book>>(e.localizedMessage?: "An unexpected error ocurred!"))
        } catch (e: IOException) {
            emit(Resource.Error<List<Book>>("Couldn't reach server. Check your interner connection"))
        }
    }


}