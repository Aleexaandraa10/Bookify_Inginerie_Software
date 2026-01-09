package com.bookifyapp.data.remote


import com.bookifyapp.data.remote.dto.userbooks.SearchResponseDto
import com.bookifyapp.data.remote.dto.summary.WorkDetailsDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OpenLibraryApi {

    @GET("search.json")
    suspend fun searchBooks(
        @Query("title") title: String? = null,
        @Query("author") authorName: String? = null,
        @Query("limit") limit: Int = 20,

        //For getting only the fields we need
        //But then we need to change the return type, NOT SearchResponseDto
        //Example: https://openlibrary.org/search.json?title=harry+potter&author=Rowling&limit=20&fields=key,title,author_name,cover_i,first_publish_year,edition_count
        //@Query("fields") fields: String = "key,title,author_name,cover_i,first_publish_year,edition_count"
    ): SearchResponseDto


    @GET("works/{workId}.json")
    suspend fun getWorkDetails(
        @Path("workId") workId: String
    ): WorkDetailsDto

}

