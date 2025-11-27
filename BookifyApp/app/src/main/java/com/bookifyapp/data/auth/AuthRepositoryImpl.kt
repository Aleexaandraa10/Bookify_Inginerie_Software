//package com.bookifyapp.data.auth
//
//import com.bookifyapp.domain.auth.AuthRepository
//import com.google.firebase.auth.FirebaseAuth
//import kotlinx.coroutines.tasks.await
//import javax.inject.Inject
//
//class AuthRepositoryImpl @Inject constructor(
//    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
//) : AuthRepository {
//
//    override suspend fun register(email: String, password: String): Result<Unit> {
//        return try {
//            auth.createUserWithEmailAndPassword(email, password).await()
//            Result.success(Unit)
//        } catch (e: Exception) {
//            Result.failure(e)
//        }
//    }
//
//    override suspend fun login(email: String, password: String): Result<Unit> {
//        return try {
//            auth.signInWithEmailAndPassword(email, password).await()
//            Result.success(Unit)
//        } catch (e: Exception) {
//            Result.failure(e)
//        }
//    }
//}

package com.bookifyapp.data.auth

import android.util.Log
import com.bookifyapp.domain.auth.AuthRepository
import com.bookifyapp.data.remote.BackendApi
import com.bookifyapp.data.remote.InitUserRequest
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import com.bookifyapp.data.local.UserPreferences


class AuthRepositoryImpl @Inject constructor(
    private val backendApi: BackendApi,
    private val userPrefs: UserPreferences,
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) : AuthRepository {


    override suspend fun register(email: String, password: String): Result<Unit> {
        return try {
            // 1. Firebase REGISTER
            auth.createUserWithEmailAndPassword(email, password).await()

            val user = auth.currentUser
                ?: return Result.failure(IllegalStateException("Firebase user is null after register"))

            // 2. luăm token-ul Firebase
            val tokenResult = user.getIdToken(true).await()
            val idToken = tokenResult.token
                ?: return Result.failure(IllegalStateException("Failed to get Firebase token"))

            // 3. apelăm backend-ul /users/init
            val username = email.substringBefore("@") // temporar, până aveți câmp dedicat
            val response = backendApi.initUser(
                token = "Bearer $idToken",
                body = InitUserRequest(
                    email = email,
                    username = username
                )
            )
            // 4. SALVĂM sqlUserId în DataStore
            userPrefs.saveSqlUserId(response.sqlUserId)

            Log.d("AuthRepo", "REGISTER OK, sqlUserId=${response.sqlUserId}")


            Log.d("AuthRepositoryImpl", "User initialized in SQL with id=${response.sqlUserId}")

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

            // 2. luăm token-ul Firebase
            val tokenResult = user.getIdToken(true).await()
            val idToken = tokenResult.token
                ?: return Result.failure(IllegalStateException("Failed to get Firebase token"))

            // 3. apelăm /users/init și la login, ca să fim siguri că userul există și în SQL
            val username = email.substringBefore("@")
            val response = backendApi.initUser(
                token = "Bearer $idToken",
                body = InitUserRequest(
                    email = email,
                    username = username
                )
            )

            // 4. SALVĂM sqlUserId în DataStore
            userPrefs.saveSqlUserId(response.sqlUserId)

            Log.d("AuthRepo", "LOGIN OK, sqlUserId=${response.sqlUserId}")

            Log.d("AuthRepositoryImpl", "User ensured in SQL with id=${response.sqlUserId}")

            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("AuthRepositoryImpl", "Login error", e)
            Result.failure(e)
        }
    }
}
