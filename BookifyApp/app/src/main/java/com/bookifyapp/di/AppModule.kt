package com.bookifyapp.di

import android.content.Context
import com.bookifyapp.data.auth.AuthRepositoryImpl
import com.bookifyapp.domain.auth.AuthRepository
import com.bookifyapp.data.remote.OpenLibraryApi
import com.bookifyapp.data.repository.OpenLibraryRepositoryImpl
import com.bookifyapp.domain.repository.OpenLibraryRepository
import com.bookifyapp.data.remote.BackendApi
import com.squareup.moshi.Moshi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Singleton
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import com.bookifyapp.data.local.UserPreferences
import com.bookifyapp.data.repository.ChatRepositoryImpl
import com.bookifyapp.domain.repository.ChatRepository
import dagger.hilt.android.qualifiers.ApplicationContext

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    private const val OPEN_LIBRARY_BASE_URL = "https://openlibrary.org/"
//    private const val BACKEND_BASE_URL = "http://10.0.2.2:3000/" // backend-ul vostru
    private const val BACKEND_BASE_URL = "https://bookify-backend-andra.onrender.com/"//server-ul e pe render

    @Provides
    @Singleton
    fun provideAuthRepository(
        backendApi: BackendApi,
        userPrefs : UserPreferences
    ): AuthRepository {
        return AuthRepositoryImpl(backendApi,userPrefs)
    }

    @Provides
    @Singleton
    fun provideOpenLibraryApi(): OpenLibraryApi {
        return Retrofit.Builder()
            .baseUrl(OPEN_LIBRARY_BASE_URL)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(OpenLibraryApi::class.java)
    }

    @Provides
    @Singleton//Mi se da aceeasi instanta la fiecare apel, pentru eficienta
    fun provideOpenLibraryRepository(openLibraryApi: OpenLibraryApi): OpenLibraryRepository {
        return OpenLibraryRepositoryImpl(openLibraryApi)
    }

    @Provides
    @Singleton
    // construieste instanta Retrofit pentru backend-ul nostru
    fun provideBackendApi(): BackendApi {
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

        // Creează un client HTTP către serverul nostru Node
        return Retrofit.Builder()
            .baseUrl(BACKEND_BASE_URL)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(BackendApi::class.java)
    }
    //Atunci cand se va folosi o instanta pentru BackendApi,
    //se va folosi functia de mai sus



    @Provides
    @Singleton
    fun provideUserPreferences(
        @ApplicationContext context: Context
    ): UserPreferences {
        return UserPreferences(context)
    }

    // In interiorul object AppModule:

    @Provides
    @Singleton
    fun provideChatRepository(api: BackendApi): ChatRepository {
        return ChatRepositoryImpl(api)
    }

}
