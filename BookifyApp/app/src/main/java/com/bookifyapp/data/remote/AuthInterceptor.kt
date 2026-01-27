package com.bookifyapp.data.remote

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import okhttp3.Interceptor
import okhttp3.Response

// fiecare request pleaca cu token-u user-ului curent
// fara asta pateam sa se faca request cu token vechi
class AuthInterceptor(
    private val auth: FirebaseAuth //instanta firebase care stie cine e user-ul logat
) : Interceptor { //inseamna ca e un OkHttp Interceptor --: se executa la fiecare request HTTP facut de Retrofit/OkHttp

    // chain = lantul interceptorilor + request curent
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking {
            auth.currentUser?.getIdToken(false)?.await()?.token
        }

        // construieste un nou request cu token-ul extras mai sus
        val req = chain.request().newBuilder().apply {
            if (!token.isNullOrBlank()) {
                header("Authorization", "Bearer $token")
            }
        }.build()

        return chain.proceed(req)
    }
}
