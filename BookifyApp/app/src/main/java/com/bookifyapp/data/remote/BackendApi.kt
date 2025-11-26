package com.bookifyapp.data.remote

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.GET
import retrofit2.http.Path

data class InitUserRequest(
    val email: String,
    val username: String
)

data class InitUserResponse(
    val sqlUserId: Int
)

// --- BOOKS ---

data class AddOrGetBookRequest(
    val openLibraryId: String,
    val title: String,
    val author: String,
    val coverUrl: String,
    val publishedYear: Int?,
    val language: String?
)

data class AddOrGetBookResponse(
    val bookId: Int
)


// --- USERBOOKS ---

data class AddBookToUserRequest(
    val userId: Int,
    val bookId: Int,
    val status: String   // "to_read", "reading", etc.
)

data class UserBookItem(
    val userId: Int,
    val bookId: Int,
    val status: String?,
    val rating: Int?,
    val notes: String?,
    val currentPage: Int?,
    val privacy: String?,
    val title: String?,
    val author: String?,
    val coverUrl: String?
)


interface BackendApi {

    @POST("users/init")
    suspend fun initUser(
        @Header("Authorization") token: String,
        @Body body: InitUserRequest
    ): InitUserResponse

    // ---------------------- BOOKS ----------------------

    @POST("books/addOrGet")
    suspend fun addOrGetBook(
        @Body body: AddOrGetBookRequest
    ): AddOrGetBookResponse



// -------------------- USERBOOKS --------------------

    @POST("userbooks/add")
    suspend fun addBookToUser(
        @Body body: AddBookToUserRequest
    )


    @GET("userbooks/{userId}")

    suspend fun getUserBooks(
        @Path("userId") userId: Int
    ): List<UserBookItem>

}
