package com.bookifyapp.data.remote

import com.squareup.moshi.Json
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path
import com.bookifyapp.data.dto.groups.GroupDto
import com.bookifyapp.data.dto.groups.GroupLocationDto
import com.bookifyapp.data.dto.groups.GroupMemberDto
import com.bookifyapp.data.dto.groups.GroupRequestDto
import com.bookifyapp.data.dto.groups.GroupSearchDto
import com.bookifyapp.data.dto.groups.HandleRequestDto
import com.bookifyapp.data.dto.groups.JoinGroupRequest
import com.bookifyapp.data.dto.groups.LeaveGroupRequest
import com.bookifyapp.data.dto.groups.MessageDto
import com.bookifyapp.data.dto.groups.RemoveMemberRequest
import com.bookifyapp.data.dto.groups.UpdateGroupLocationRequest
import com.bookifyapp.data.dto.recommendations.TopRatedBooksResponseDto
import com.bookifyapp.data.dto.recommendations.WeeklyRecommendationsResponseDto
import com.bookifyapp.data.dto.userbooks.PublicBookDto
import com.bookifyapp.data.dto.userbooks.PublicUserDto
import com.bookifyapp.data.dto.summary.SummaryRequestDto
import com.bookifyapp.data.dto.summary.SummaryResponseDto
import com.bookifyapp.domain.model.GroupCoordinates
import com.bookifyapp.presentation.group.seeAllGroupsOnMap.GroupLocation
import com.squareup.moshi.JsonClass
import retrofit2.Response
import retrofit2.http.DELETE
import retrofit2.http.HTTP
import retrofit2.http.Query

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

data class BookDetailsResponse(
    @Json(name = "Id")
    val id: Int,

    @Json(name = "OpenLibraryId")
    val openLibraryId: String?,

    @Json(name = "Title")
    val title: String?,

    @Json(name = "Author")
    val author: String?,

    @Json(name = "CoverUrl")
    val coverUrl: String?,

    @Json(name = "PublishedYear")
    val publishedYear: Int?,

    @Json(name = "Language")
    val language: String?
)

data class AddOrGetBookRequest(
    val openLibraryId: String,
    val title: String,
    val author: String?,
    val coverUrl: String?,
    val publishedYear: Int?,
    val language: String?
)

data class AddOrGetBookResponse(
    val bookId: Int
)


data class UserBooksDetails(
    @Json(name = "UserId")
    val userId: Int,

    @Json(name = "BookId")
    val bookId: Int,

    @Json(name = "Status")
    val status: String,

    @Json(name = "Rating")
    val rating: Int?,

    @Json(name = "Notes")
    val notes: String?,

    @Json(name = "CurrentPage")
    val currentPage: Int?,

    @Json(name = "Privacy")
    val privacy: String?
)

data class GetUserBooksResponse(
    val userBooks: UserBooksDetails
)

data class AddBookToUserRequest(
    val userId: Int,
    val bookId: Int,
    val status: String   // "to_read", "reading", etc.
)

data class UpdateBookDetailsRequest(
    val userId: Int,
    val bookId: Int,
    val status: String,
    val rating: Int?,
    val notes: String?,
    val currentPage: Int?,
    val privacy: String?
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

data class CreateGroupRequest(
    val groupName: String,
    val topic: String,
    val adminUserId: Int
)

data class SendMessageRequest(
    val groupId: Int,
    val userId: Int,
    val content: String
)

data class CreateGroupResponse(
    val message: String,
    val groupId: Int
)

data class MessageResponse(val message: String)

interface BackendApi {

    // =============================================================================================
    //                                           USERS
    // =============================================================================================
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

    // ---------------------- Vizualizare profile/biblioteca user din grup ----------------------
    @GET("users/{id}/public")
    suspend fun getPublicUser(
        @Path("id") userId: Int
    ): PublicUserDto

    @GET("users/{userId}/public-books")
    suspend fun getPublicBooks(
        @Path("userId") userId: Int,
        @Query("status") status: String = "ALL"
    ): List<PublicBookDto>



    // =============================================================================================
    //                                           BOOKS
    // =============================================================================================
    @GET("books/{bookId}")
    suspend fun getBook(
        @Path("bookId") bookId: Int
    ): BookDetailsResponse


    @POST("books/addOrGet")
    suspend fun addOrGetBook(
        @Body body: AddOrGetBookRequest
    ): AddOrGetBookResponse




    // =============================================================================================
    //                                      USERBOOKS
    // =============================================================================================
    @GET("userbooks/details/{userId}/{bookId}")
    suspend fun getUserBook(
        @Path("userId") userId: Int,
        @Path("bookId") bookId: Int
    ): GetUserBooksResponse

    @POST("userbooks/add")
    suspend fun addBookToUser(
        @Body body: AddBookToUserRequest
    ): MessageResponse // ne va intoarce un ab de tip MessageResponse

    @POST("userbooks/remove")
    suspend fun removeBookFromUser(
        @Body body: RemoveBookFromUserRequest
    ): MessageResponse

    @PUT("userbooks/update")
    suspend fun updateBookDetails(
        @Body body: UpdateBookDetailsRequest
    ): MessageResponse

    @GET("userbooks/{userId}")
    suspend fun getUserBooks(
        @Path("userId") userId: Int
    ): List<UserBookItem>


    // =============================================================================================
    //                                           GROUPS
    // =============================================================================================

    // 1. Creeaza un grup nou
    // Node.js: app.post("/groups/create", ...)
    @POST("groups/create")
    suspend fun createGroup(
        @Body body: CreateGroupRequest
    ): CreateGroupResponse

    // 2. Ia grupurile utilizatorului
    // Node.js: app.get("/groups/user/:userId", ...)
    @GET("groups/user/{userId}")
    suspend fun getUserGroups(
        @Path("userId") userId: Int
    ): List<GroupDto>

    // 3. Trimite un mesaj
    // Node.js: app.post("/groups/message/send", ...)
    @POST("groups/message/send")
    suspend fun sendMessage(
        @Body body: SendMessageRequest
    ): MessageResponse

    // 4. Sterge un mesaj
    // Node.js: app.get("/groups/message/:messageId", ...)
    @DELETE("groups/message/{messageId}")
    suspend fun deleteMessage(
        @Path("messageId") messageId: Int
    ): MessageResponse

    // 5. Ia mesajele dintr-un grup
    // Node.js: app.get("/groups/:groupId/messages", ...)
    @GET("groups/{groupId}/messages")
    suspend fun getMessages(
        @Path("groupId") groupId: Int
    ): List<MessageDto>

    // --- SEARCH & JOIN ---

    @GET("groups/search")
    suspend fun searchGroups(
        @Query("query") query: String,
        @Query("userId") userId: Int
    ): List<GroupSearchDto>

    @POST("groups/join")
    suspend fun joinGroup(@Body body: JoinGroupRequest): MessageResponse

    // --- ADMIN ACTIONS ---

    @GET("groups/{groupId}/requests")
    suspend fun getGroupRequests(@Path("groupId") groupId: Int): List<GroupRequestDto>

    @POST("groups/requests/handle")
    suspend fun handleRequest(@Body body: HandleRequestDto): MessageResponse


    @GET("groups/{groupId}/members")
    suspend fun getGroupMembers(@Path("groupId") groupId: Int): List<GroupMemberDto>

    @POST("groups/leave")
    suspend fun leaveGroup(@Body body: LeaveGroupRequest): MessageResponse

    @POST("groups/remove")
    suspend fun removeMember(@Body body: RemoveMemberRequest): MessageResponse


    @DELETE("groups/{groupId}")
    suspend fun deleteGroup(@Path("groupId") groupId: Int): MessageResponse




    // =================== Groups Location On Map

    @GET("groups/locations")
    suspend fun getGroupsLocations(
        @Header("Authorization") token: String,
    ): List<GroupLocationDto>

    @GET("groups/{groupId}/location")
    suspend fun getGroupLocation(
        @Path("groupId") groupId: Int,
        @Header("Authorization") token: String
    ): GroupCoordinates

    @PUT("groups/{groupId}/update-location")
    suspend fun updateGroupLocation(
        @Path("groupId") groupId: Int,
        @Header("Authorization") token: String,
        @Body body: UpdateGroupLocationRequest
    ): MessageResponse


    // =============================================================================================
    //                                           AI
    // =============================================================================================

    @POST("ai/summary")
    suspend fun generateSummary(
        @Body body: SummaryRequestDto
    ): SummaryResponseDto


    // =============================================================================================
    //                                        RECOMMENDATION
    // =============================================================================================
    @GET("recommendations/weekly")
    suspend fun getWeeklyRecommendations(
        @Header("Authorization") token: String,
        @Query("groupId") groupId: Int? = null,
        @Query("limit") limit: Int = 10
    ): WeeklyRecommendationsResponseDto


    @GET("recommendations/top-rated")
    suspend fun getTopRatedBooks(
        @Header("Authorization") token: String,
        @Query("limit") limit: Int = 10
    ): TopRatedBooksResponseDto
}
