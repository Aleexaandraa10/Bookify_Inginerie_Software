package com.bookifyapp.data.repository

import com.bookifyapp.data.dto.groups.UpdateGroupLocationRequest
import com.bookifyapp.data.dto.groups.toGroupLocation
import com.bookifyapp.data.remote.BackendApi
import com.bookifyapp.domain.model.GroupCoordinates
import com.bookifyapp.domain.model.toUi
import com.bookifyapp.domain.repository.GroupRepository
import com.bookifyapp.presentation.group.seeAllGroupsOnMap.GroupLocation
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import retrofit2.HttpException
import javax.inject.Inject

class GroupRepositoryImpl @Inject constructor(
    private val api: BackendApi,
    private val auth: FirebaseAuth
): GroupRepository {


    // cache simplu în memorie (pe durata vieții aplicației)
    private var cachedToken: String? = null


    override suspend fun getAllGroupsLocations(): List<GroupLocation> {

        val token = getBearerToken(forceRefresh = false)

        return try {
            val resp = api.getGroupsLocations(token)

            resp.map { it.toGroupLocation() }

        } catch (e: HttpException) {
            // dacă tokenul a expirat și backend-ul răspunde 401, încercăm o singură dată cu refresh
            if (e.code() == 401) {
                val refreshed = getBearerToken(forceRefresh = true)
                val resp2 = api.getGroupsLocations(refreshed)

                return resp2.map { it.toGroupLocation() }
            }
            throw e
        }
    }

    override suspend fun getGroupLocation(groupId: Int): GroupCoordinates {

        val token = getBearerToken(forceRefresh = false)

        return try{

            val resp = api.getGroupLocation(groupId = groupId, token = token)

            resp

        } catch (e: HttpException){
            // dacă tokenul a expirat și backend-ul răspunde 401, încercăm o singură dată cu refresh
            if (e.code() == 401) {
                val refreshed = getBearerToken(forceRefresh = true)
                val resp2 = api.getGroupLocation(groupId = groupId, token = refreshed)

                return resp2
            }
            throw e
        }

    }

    override suspend fun updateGroupLocation(groupId: Int, userId: Int, latitude: Double, longitude: Double): String {

        val token = getBearerToken(forceRefresh = false)

        return try{

            val resp = api.updateGroupLocation(
                groupId = groupId,
                token = token,
                body = UpdateGroupLocationRequest(userId, latitude, longitude)
            )

            resp.message

        }catch (e: HttpException){
            // dacă tokenul a expirat și backend-ul răspunde 401, încercăm o singură dată cu refresh
            if (e.code() == 401) {
                val refreshed = getBearerToken(forceRefresh = true)
                val resp2 = api.updateGroupLocation(
                    groupId = groupId,
                    token = refreshed,
                    body = UpdateGroupLocationRequest(userId, latitude, longitude)
                )

                return resp2.message
            }
            throw e
        }
    }



    private suspend fun getBearerToken(forceRefresh: Boolean): String {
        if (!forceRefresh) {
            cachedToken?.let { return it }
        }

        val user = auth.currentUser
            ?: throw IllegalStateException("User not logged in")

        val tokenResult = user.getIdToken(forceRefresh).await()
        val idToken = tokenResult.token
            ?: throw IllegalStateException("Failed to get Firebase token")

        val bearer = "Bearer $idToken"
        cachedToken = bearer
        return bearer
    }

}