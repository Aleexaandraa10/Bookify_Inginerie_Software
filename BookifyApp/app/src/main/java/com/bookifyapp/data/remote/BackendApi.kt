package com.bookifyapp.data.remote

import com.squareup.moshi.Json
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

data class InitUserRequest(
    val email: String,
    val username: String,
    val age: Int?,
    val country: String?,
    val bio: String?,
    val photoUrl: String?
)

data class UserResponse(
    val id: Int,
    val firebaseUid: String?,
    val email: String?,
    val username: String?,
    val age: Int?,
    val country: String?,
    val bio: String?,
    val photoUrl: String?
)
data class UpdateUserRequest(
    val username: String?,
    val bio: String?,
    val country: String?,
    val photoUrl: String?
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

data class RemoveBookFromUserRequest(
    val userId: Int,
    val bookId: Int
)

data class UserBookItem(
    @Json(name = "UserId")
    val userId: Int,

    @Json(name = "BookId")
    val bookId: Int,

    @Json(name = "Status")
    val status: String?,

    @Json(name = "Rating")
    val rating: Int?,

    @Json(name = "Notes")
    val notes: String?,

    @Json(name = "CurrentPage")
    val currentPage: Int?,

    @Json(name = "Privacy")
    val privacy: String?,

    @Json(name = "Title")
    val title: String?,

    @Json(name = "Author")
    val author: String?,

    @Json(name = "CoverUrl")
    val coverUrl: String?
)



interface BackendApi {

    @POST("users/init")
    suspend fun initUser(
        @Header("Authorization") token: String,
        @Body body: InitUserRequest
    ): InitUserResponse

    @GET("users/{id}")
    suspend fun getUser(
        @Path("id") userId: Int
    ): UserResponse

    @PUT("users/{id}/update")
    suspend fun updateUser(
        @Path("id") userId: Int,
        @Body body: UpdateUserRequest
    ): MessageResponse


    // ---------------------- BOOKS ----------------------

    @POST("books/addOrGet")
    suspend fun addOrGetBook(
        @Body body: AddOrGetBookRequest
    ): AddOrGetBookResponse



// -------------------- USERBOOKS --------------------

    data class MessageResponse(val message: String)

    @POST("userbooks/add")
    suspend fun addBookToUser(
        @Body body: AddBookToUserRequest
    ): MessageResponse // ne va intoarce un ab de tip MessageResponse

    @POST("userbooks/remove")
    suspend fun removeBookFromUser(
        @Body body: RemoveBookFromUserRequest
    ): MessageResponse


    @GET("userbooks/{userId}")

    suspend fun getUserBooks(
        @Path("userId") userId: Int
    ): List<UserBookItem>

}
