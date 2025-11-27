//package com.bookifyapp.di
//
//import com.bookifyapp.data.auth.AuthRepositoryImpl
//import com.bookifyapp.domain.auth.AuthRepository
//import com.bookifyapp.data.remote.OpenLibraryApi
//import com.bookifyapp.data.repository.OpenLibraryRepositoryImpl
//import com.bookifyapp.domain.repository.OpenLibraryRepository
//import dagger.Module
//import dagger.Provides
//import dagger.hilt.InstallIn
//import dagger.hilt.components.SingletonComponent
//import retrofit2.Retrofit
//import retrofit2.converter.moshi.MoshiConverterFactory
//import javax.inject.Singleton
//
//@Module
//@InstallIn(SingletonComponent::class)
//object AppModule {
//
//    private const val BASE_URL = "https://openlibrary.org/"
//
//    @Provides
//    @Singleton
//    fun provideAuthRepository(): AuthRepository {
//        return AuthRepositoryImpl()
//    }
//
//    @Provides
//    @Singleton
//    fun provideOpenLibraryApi(): OpenLibraryApi {
//        return Retrofit.Builder()
//            .baseUrl(BASE_URL)
//            .addConverterFactory(MoshiConverterFactory.create())
//            .build()
//            .create(OpenLibraryApi::class.java)
//    }
//
//    @Provides
//    @Singleton
//    fun provideOpenLibraryRepository(openLibraryApi: OpenLibraryApi): OpenLibraryRepository {
//        return OpenLibraryRepositoryImpl(openLibraryApi)
//    }
//}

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
import dagger.hilt.android.qualifiers.ApplicationContext

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    private const val OPEN_LIBRARY_BASE_URL = "https://openlibrary.org/"
    private const val BACKEND_BASE_URL = "http://10.0.2.2:3000/" // backend-ul vostru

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
    fun provideOpenLibraryRepository(openLibraryApi: OpenLibraryApi): OpenLibraryRepository {
        return OpenLibraryRepositoryImpl(openLibraryApi)
    }

    @Provides
    @Singleton
    fun provideBackendApi(): BackendApi {
        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

        return Retrofit.Builder()
            .baseUrl(BACKEND_BASE_URL)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(BackendApi::class.java)
    }

    @Provides
    @Singleton
    fun provideUserPreferences(
        @ApplicationContext context: Context
    ): UserPreferences {
        return UserPreferences(context)
    }

}
