package com.bookifyapp.integrationTests

import com.bookifyapp.data.remote.OpenLibraryApi
import com.bookifyapp.data.repository.OpenLibraryRepositoryImpl
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

/**
 * PURE INTEGRATION TEST - EXTERNAL API (DATA LAYER)
 *
 * Categorie: Integration Test (External Services & Data Mapping)
 *
 * De ce se incadreaza aici?
 * Acest test verifica integrarea aplicatiei cu un serviciu extern (Open Library), fara a depinde de conexiunea
 * la internet reala. Este un test de integare "pur" pentru stratul de date (Repository), deoarece nu folosim
 * Mock-uri pentru logica interna (Moshi, Retrofit), ci le instantiem real. Folosim `MockWebServer` doar
 * pentru a simula "capatul firului" (raspunsul HTTP).
 *
 * Ce testam exact?
 * 1. Data Parsing Contract: Verificam daca structura JSON specifica Open Library (cu campuri precum "docs",
 *    "author_name", "cover_i") este mapata corect in obiectele Kotlin (`BookDto`).
 *    Acest lucru este crucial: daca API-ul extern isi schimba formatul, acest test ne va avertiza (spre deosebire de Unit Tests).
 *
 * 2. Library Integration: Validam configurarea corecta a librariilor de retea (Retrofit) si serializare (Moshi)
 *    in contextul Repository-ului.
 */

class OpenLibraryRepositoryIntegrationTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var api: OpenLibraryApi
    private lateinit var repository: OpenLibraryRepositoryImpl

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

        api = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(OpenLibraryApi::class.java)

        repository = OpenLibraryRepositoryImpl(api)
    }

    @After
    fun teardown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `searchBooks parses JSON response correctly into BookDto list`() = runTest {
        val jsonResponse = """
            {
                "numFound": 1,
                "start": 0,
                "numFoundExact": true,
                "docs": [
                    {
                        "key": "/works/OL123W",
                        "title": "The Great Gatsby",
                        "author_name": ["F. Scott Fitzgerald"],
                        "first_publish_year": 1925,
                        "cover_i": 555
                    }
                ],
                "num_found": 1,
                "q": "",
                "documentation_url": ""
            }
        """.trimIndent()

        mockWebServer.enqueue(MockResponse().setBody(jsonResponse).setResponseCode(200))

        val result = repository.searchBooks("The Great Gatsby", "Fitzgerald")

        Assert.assertEquals(1, result.size)

        val book = result[0]
        Assert.assertEquals("The Great Gatsby", book.title)
        Assert.assertEquals("/works/OL123W", book.key)
        Assert.assertEquals("F. Scott Fitzgerald", book.authorName?.get(0))
        Assert.assertEquals(1925, book.firstPublishYear)
    }
}