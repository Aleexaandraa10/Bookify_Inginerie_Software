package com.bookifyapp.e2eTests

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.navigation.compose.rememberNavController
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.bookifyapp.common.Resource
import com.bookifyapp.common.UserPreferences
import com.bookifyapp.data.remote.AddOrGetBookResponse
import com.bookifyapp.data.remote.BackendApi
import com.bookifyapp.data.remote.MessageResponse
import com.bookifyapp.domain.model.Book
import com.bookifyapp.domain.usecase.SearchBooksToAddUseCase
import com.bookifyapp.presentation.library.LibraryViewModel
import com.bookifyapp.presentation.library.addBook.BookAddingViewModel
import com.bookifyapp.presentation.library.addBook.BookSearchScreen
import com.bookifyapp.presentation.ui.theme.BookifyAppTheme
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

/**
 * END-TO-END (E2E) / UI TEST - HAPPY PATH (SCENARIU POZITIV)
 *
 * Categorie: User Journey / Functional UI Testing
 *
 * De ce se incadreaza aici?
 * Acest test valideaza un flux complet ("User Journey") de la interactiunea vizuala pana la logica de backend.
 * Spre deosebire de testele unitare, aici ridicam intregul ecran (`BookSearchScreen`) si simulam gesturi
 * reale (tastare, click) folosind `Compose UI Test Rule` si `Robolectric`.
 * Desi folosim Mock-uri pentru retea (pentru stabilitate si viteza), restul arhitecturii (ViewModel, UseCase, Repository) este reala.
 *
 * Ce testam exact?
 * 1. UI Interaction: Simulam un utilizator care tasteaza "Dune" in campul de titlu si apasa butonul de cautare.
 * 2. Visual Feedback: Verificam daca lista de rezultate se actualizeaza pe ecran si afiseaza corect cartea returnata.
 * 3. Full Flow Integration: Verificam daca un click pe cartea din lista declanseaza intregul lant de comenzi
 *    care duce la apelarea finala a API-ului de salvare (`addBookToUser`).
 */

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33])
class BookSearchE2ETest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val mockUseCase = mockk<SearchBooksToAddUseCase>()
    private val mockBackendApi = mockk<BackendApi>(relaxed = true)
    private val mockUserPrefs = mockk<UserPreferences>()

    private val mockLibraryViewModel = mockk<LibraryViewModel>(relaxed = true)

    @Test
    fun userJourney_SearchBook_and_AddIt() {
        val searchQuery = "Dune"

        val foundBook = Book(
            title = "Dune",
            authorName = listOf("Frank Herbert"),
            key = "/works/OL_DUNE",
            coverUrl = ""
        )

        every { mockUseCase(title = searchQuery, authorName = "") } returns flowOf(
            Resource.Loading(),
            Resource.Success(listOf(foundBook))
        )

        every { mockUserPrefs.sqlUserIdFlow } returns flowOf(101)

        coEvery { mockBackendApi.addOrGetBook(any()) } returns AddOrGetBookResponse(bookId = 50)
        coEvery { mockBackendApi.addBookToUser(any()) } returns MessageResponse("Success")

        val realBookAddingViewModel = BookAddingViewModel(
            searchBooksToAddUseCase = mockUseCase,
            backendApi = mockBackendApi,
            userPrefs = mockUserPrefs
        )

        composeTestRule.setContent {
            BookifyAppTheme {
                BookSearchScreen(
                    navController = rememberNavController(),
                    libraryViewModel = mockLibraryViewModel,
                    bookAddingViewModel = realBookAddingViewModel
                )
            }
        }


        composeTestRule.onNodeWithText("Title").performTextInput(searchQuery)

        composeTestRule.onNodeWithText("Search").performClick()


        composeTestRule
            .onAllNodesWithText("Dune")
            .onLast()
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Frank Herbert").assertIsDisplayed()


        composeTestRule
            .onAllNodesWithText("Dune")
            .onLast()
            .performClick()


        coVerify {
            mockBackendApi.addOrGetBook(match {
                it.title == "Dune" && it.openLibraryId == "OL_DUNE"
            })
        }

        coVerify {
            mockBackendApi.addBookToUser(match {
                it.userId == 101 && it.bookId == 50
            })
        }
    }
}