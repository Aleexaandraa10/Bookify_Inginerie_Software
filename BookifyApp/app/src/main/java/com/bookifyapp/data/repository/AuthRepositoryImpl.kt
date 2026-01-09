package com.bookifyapp.data.repository

import android.util.Log
import com.bookifyapp.data.local.UserPreferences
import com.bookifyapp.data.remote.BackendApi
import com.bookifyapp.data.remote.InitUserRequest
import com.bookifyapp.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val backendApi: BackendApi,
    private val userPrefs: UserPreferences,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : AuthRepository {


    override suspend fun register(
        email: String,
        password: String,
        username: String,
        age: Int?,
        country: String,
        bio: String,
        photoUrl: String?
    ): Result<Unit> {

        return try {
            // 1. Firebase REGISTER
            auth.createUserWithEmailAndPassword(email, password).await()

            val user = auth.currentUser
                ?: return Result.failure(IllegalStateException("Firebase user is null after register"))

            // 2. Luăm token Firebase
            val tokenResult = user.getIdToken(true).await()
            val idToken = tokenResult.token
                ?: return Result.failure(IllegalStateException("Failed to get Firebase token"))

            // 3. Apelăm backend-ul /users/init CU TOATE datele userului
            val response = backendApi.initUser(
                token = "Bearer $idToken",
                body = InitUserRequest(
                    email = email,
                    username = username,
                    age = age,
                    country = country,
                    bio = bio,
                    photoUrl = photoUrl
                )
            )

            // 4. Salvăm sqlUserId
            userPrefs.saveSqlUserId(response.sqlUserId)

            Log.d("AuthRepositoryImpl", "REGISTER OK, sqlUserId=${response.sqlUserId}")

            Result.success(Unit)

        } catch (e: Exception) {
            Log.e("AuthRepositoryImpl", "Register error", e)
            Result.failure(e)
        }
    }


    override suspend fun login(email: String, password: String): Result<Unit> {
        return try {
            // 1. Firebase LOGIN
            auth.signInWithEmailAndPassword(email, password).await()

            val user = auth.currentUser
                ?: return Result.failure(IllegalStateException("Firebase user is null after login"))

            // 2. Token Firebase
            val tokenResult = user.getIdToken(true).await()
            val idToken = tokenResult.token
                ?: return Result.failure(IllegalStateException("Failed to get Firebase token"))

            // 3. Apelăm /users/init doar cu email și username = null
            //    (backend-ul folosește FirebaseUid pentru identificare)
            val response = backendApi.initUser(
                token = "Bearer $idToken",
                body = InitUserRequest(
                    email = email,
                    username = "",   // nu trimitem username la login
                    age = null,
                    country = null,
                    bio = null,
                    photoUrl = null
                )
            )

            // 4. Salvăm sqlUserId
            userPrefs.saveSqlUserId(response.sqlUserId)

            Log.d("AuthRepositoryImpl", "LOGIN OK, sqlUserId=${response.sqlUserId}")

            Result.success(Unit)

        } catch (e: Exception) {
            Log.e("AuthRepositoryImpl", "Login error", e)
            Result.failure(e)
        }
    }
}