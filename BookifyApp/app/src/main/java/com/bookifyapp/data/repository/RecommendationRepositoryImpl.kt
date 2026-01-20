package com.bookifyapp.data.repository

import com.bookifyapp.data.remote.BackendApi
import com.bookifyapp.domain.model.RecommendedBook
import com.bookifyapp.domain.model.TopRatedBook
import com.bookifyapp.domain.model.toUi
import com.bookifyapp.domain.repository.RecommendationRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecommendationRepositoryImpl @Inject constructor(
    private val api: BackendApi,
    private val auth: FirebaseAuth
) : RecommendationRepository {

    // cache simplu în memorie (pe durata vieții aplicației)
    private var cachedToken: String? = null

    override suspend fun getWeeklyRecommendations(groupId: Int?, limit: Int): List<RecommendedBook> {
        val token = getBearerToken(forceRefresh = false)

        return try {
            val resp = api.getWeeklyRecommendations(
                token = token,
                groupId = groupId,
                limit = limit
            )
            resp.items.map { it.toUi() }

        } catch (e: HttpException) {
            // dacă tokenul a expirat și backend-ul răspunde 401, încercăm o singură dată cu refresh
            if (e.code() == 401) {
                val refreshed = getBearerToken(forceRefresh = true)
                val resp2 = api.getWeeklyRecommendations(
                    token = refreshed,
                    groupId = groupId,
                    limit = limit
                )
                return resp2.items.map { it.toUi() }
            }
            throw e
        }
    }


    override suspend fun getTopRatedBooks(limit: Int): List<TopRatedBook> {
        val token = getBearerToken(forceRefresh = false)

        return try {
            val resp = api.getTopRatedBooks(
                token = token,
                limit = limit
            )
            resp.items.map { it.toUi() }

        } catch (e: HttpException) {
            // dacă tokenul a expirat și backend-ul răspunde 401, încercăm o singură dată cu refresh
            if (e.code() == 401) {
                val refreshed = getBearerToken(forceRefresh = true)
                val resp2 = api.getTopRatedBooks(
                    token = refreshed,
                    limit = limit
                )
                return resp2.items.map { it.toUi() }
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
