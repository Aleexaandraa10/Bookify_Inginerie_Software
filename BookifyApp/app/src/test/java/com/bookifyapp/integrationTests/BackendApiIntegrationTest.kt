package com.bookifyapp.integrationTests

import com.bookifyapp.data.remote.BackendApi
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
 * COMPLEX INTEGRATION TEST - BACKEND API (NETWORKING & DATA MAPPING)
 *
 * Categorie: Integration Test (Data Layer & Infrastructure)
 *
 * De ce se incadreaza aici?
 * Acest test verifica infrastructura de retea a aplicatiei. Nu testam logica de business (UseCase),
 * ci corectitudinea "instalatiei" care comunica cu serverul. Folosim `MockWebServer` pentru a ridica
 * un server HTTP real pe localhost, permitandu-ne sa testam intregul stack de retea (Retrofit + OkHttp + Moshi)
 * intr-un mediu controlat, fara a depinde de serverul de productie (Cloud).
 *
 * Ce testam exact?
 * 1. Request Construction (Protocol & Security): Verificam daca Retrofit construieste corect cererea HTTP.
 *    Este critic sa validam ca Header-ul de Autorizare ("Bearer token") este atasat corect (pentru securitate)
 *    si ca parametrii de filtrare (Query Params: groupId, limit) sunt formati corect in URL.
 *
 * 2. Complex Response Parsing (Robustness): Backend-ul returneaza structuri de date complexe (liste imbricate,
 *    obiecte in obiecte). Testam capacitatea parser-ului JSON (Moshi) de a mapa corect aceste date in obiecte Kotlin,
 *    inclusiv gestionarea campurilor optionale (nullable), asigurand ca aplicatia nu da Crash daca serverul trimite null.
 */
class BackendApiIntegrationTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var api: BackendApi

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
            .create(BackendApi::class.java)
    }

    @After
    fun teardown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `getWeeklyRecommendations sends correct Headers, Query Params and parses Complex JSON`() = runTest {

        val complexJsonResponse = """
            {
              "generatedAt": "2024-05-20T10:00:00Z",
              "groupId": 100,
              "items": [
                {
                  "bookId": 55,
                  "openLibraryId": "/works/OL999",
                  "title": "Complex Integration",
                  "author": "Victor",
                  "score": 4.5,
                  "reason": "Popular in group",
                  "sourceUserId": 9,
                  "sourceUsername": "admin_user" 
                },
                {
                  "bookId": 56,
                  "title": "Simple Book",
                  "score": 2.0,
                  "reason": "Random",
                  "sourceUsername": null
                }
              ]
            }
        """.trimIndent()

        mockWebServer.enqueue(MockResponse().setBody(complexJsonResponse).setResponseCode(200))


        val fakeToken = "Bearer abc_123_token"
        val response = api.getWeeklyRecommendations(
            token = fakeToken,
            groupId = 100,
            limit = 5
        )


        val recordedRequest = mockWebServer.takeRequest()

        Assert.assertEquals(fakeToken, recordedRequest.getHeader("Authorization"))

        val requestUrl = recordedRequest.requestUrl!!
        Assert.assertEquals("/recommendations/weekly", requestUrl.encodedPath)
        Assert.assertEquals("100", requestUrl.queryParameter("groupId"))
        Assert.assertEquals("5", requestUrl.queryParameter("limit"))


        Assert.assertEquals(100, response.groupId)
        Assert.assertEquals(2, response.items.size)

        val firstBook = response.items[0]
        Assert.assertEquals("Complex Integration", firstBook.title)
        Assert.assertEquals("admin_user", firstBook.sourceUsername)

        val secondBook = response.items[1]
        Assert.assertNull(secondBook.sourceUsername)
    }
}