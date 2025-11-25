package com.bookifyapp.di

import com.bookifyapp.data.auth.AuthRepositoryImpl
import com.bookifyapp.domain.auth.AuthRepository
import com.bookifyapp.data.remote.OpenLibraryApi
import com.bookifyapp.data.repository.OpenLibraryRepositoryImpl
import com.bookifyapp.domain.repository.OpenLibraryRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    private const val BASE_URL = "https://openlibrary.org/"

    @Provides
    @Singleton
    fun provideAuthRepository(): AuthRepository {
        return AuthRepositoryImpl()
    }

    @Provides
    @Singleton
    fun provideOpenLibraryApi(): OpenLibraryApi {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(OpenLibraryApi::class.java)
    }

    @Provides
    @Singleton
    fun provideOpenLibraryRepository(openLibraryApi: OpenLibraryApi): OpenLibraryRepository {
        return OpenLibraryRepositoryImpl(openLibraryApi)
    }
}