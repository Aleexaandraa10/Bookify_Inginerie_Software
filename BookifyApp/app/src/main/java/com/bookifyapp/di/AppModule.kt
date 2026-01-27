package com.bookifyapp.di

import android.content.Context
import com.bookifyapp.data.repository.AuthRepositoryImpl
import com.bookifyapp.domain.repository.AuthRepository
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
import com.bookifyapp.common.UserPreferences
import com.bookifyapp.data.remote.AuthInterceptor
import com.bookifyapp.data.repository.ChatRepositoryImpl
import com.bookifyapp.data.repository.GroupRepositoryImpl
import com.bookifyapp.data.repository.RecommendationRepositoryImpl
import com.bookifyapp.data.repository.SummaryRepositoryImpl
import com.bookifyapp.domain.repository.ChatRepository
import com.bookifyapp.domain.repository.GroupRepository
import com.bookifyapp.domain.repository.RecommendationRepository
import com.bookifyapp.domain.repository.SummaryRepository
import com.google.firebase.auth.FirebaseAuth
import dagger.Binds
import dagger.hilt.android.qualifiers.ApplicationContext
import okhttp3.OkHttpClient

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    private const val OPEN_LIBRARY_BASE_URL = "https://openlibrary.org/"
    //private const val BACKEND_BASE_URL = "http://10.0.2.2:3000/" // backend-ul vostru
    //private const val BACKEND_BASE_URL = "https://serverbookify.onrender.com/"
    //private const val BACKEND_BASE_URL = "https://serverbookify-5y5w.onrender.com/"
    //private const val BACKEND_BASE_URL = "https://serverbookify-trnr.onrender.com"
    private const val BACKEND_BASE_URL = "https://serverbookify-8oic.onrender.com"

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
    @Singleton
    fun provideSummaryRepository(api: BackendApi): SummaryRepository {
        return SummaryRepositoryImpl(api)
    }

    @Provides
    @Singleton
    fun provideFirebaseAuth(): FirebaseAuth {
        return FirebaseAuth.getInstance()
    }

    @Provides
    @Singleton
    fun provideRecommendationRepository(
        api: BackendApi,
        auth: FirebaseAuth
    ): RecommendationRepository {
        return RecommendationRepositoryImpl(api, auth)
    }

    @Provides
    @Singleton//Mi se da aceeasi instanta la fiecare apel, pentru eficienta
    fun provideOpenLibraryRepository(openLibraryApi: OpenLibraryApi): OpenLibraryRepository {
        return OpenLibraryRepositoryImpl(openLibraryApi)
    }

    @Provides
    @Singleton
    // construieste instanta Retrofit pentru backend-ul nostru
//    fun provideBackendApi(): BackendApi {
//        val moshi = Moshi.Builder()
//            .add(KotlinJsonAdapterFactory())
//            .build()
//
//        // Creează un client HTTP către serverul nostru Node
//        return Retrofit.Builder()
//            .baseUrl(BACKEND_BASE_URL)
//            .addConverterFactory(MoshiConverterFactory.create(moshi))
//            .build()
//            .create(BackendApi::class.java)
//    }

    fun provideBackendApi(okHttpClient: OkHttpClient): BackendApi {
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

        return Retrofit.Builder()
            .baseUrl(BACKEND_BASE_URL)
            .client(okHttpClient) // ofer clientul cu interceptor
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(BackendApi::class.java)
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(auth: FirebaseAuth): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(auth))
            .build()
    }

    @Provides
    @Singleton
    fun provideUserPreferences(
        @ApplicationContext context: Context
    ): UserPreferences {
        return UserPreferences(context)
    }

    @Provides
    @Singleton
    fun provideChatRepository(api: BackendApi): ChatRepository {
        return ChatRepositoryImpl(api)
    }


    @Provides
    @Singleton
    fun provideGroupRepository(api: BackendApi, auth: FirebaseAuth): GroupRepository {
        return GroupRepositoryImpl(api, auth)
    }




}
