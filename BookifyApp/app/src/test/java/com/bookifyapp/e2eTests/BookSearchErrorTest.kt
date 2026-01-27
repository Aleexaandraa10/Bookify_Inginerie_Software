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
import com.bookifyapp.data.remote.BackendApi
import com.bookifyapp.domain.model.Book
import com.bookifyapp.domain.usecase.SearchBooksToAddUseCase
import com.bookifyapp.presentation.library.LibraryViewModel
import com.bookifyapp.presentation.library.addBook.BookAddingViewModel
import com.bookifyapp.presentation.library.addBook.BookSearchScreen
import com.bookifyapp.presentation.ui.theme.BookifyAppTheme
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowToast
import java.io.IOException

/**
 * END-TO-END (E2E) / UI TEST - NEGATIVE SCENARIOS
 *
 * Categorie: User Journey / Error Handling & Resilience
 *
 * De ce se incadreaza aici?
 * Acest test simuleaza comportamentul utilizatorului intr-un mediu grafic complet (UI), dar se concentreaza
 * pe scenariile "Negative" (ce se intampla cand ceva nu merge bine).
 * Este critic pentru o aplicatie robusta sa nu dea Crash, ci sa ofere feedback vizual (Graceful Degradation).
 *
 * Ce testam exact?
 * 1. Network Error Handling (Search): Simulam o eroare de retea (ex: "No Internet") venita din UseCase.
 *    Verificam daca UI-ul afiseaza mesajul de eroare intr-un element Text rosu, vizibil utilizatorului.
 *
 * 2. Backend Error Handling (Add Book): Simulam un scenariu in care cautarea merge, dar salvarea cartii
 *    esueaza pe server (ex: eroare 500). Verificam daca UI-ul informeaza utilizatorul printr-un Toast.
 *    *Nota:* Folosim `ShadowToast` din Robolectric pentru a intercepta mesajele de sistem Android care nu sunt
 *    parte din ierarhia standard de View-uri Compose.
 */

@RunWith(AndroidJUnit4::class)
@Config(sdk = [33])
class BookSearchErrorTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val mockUseCase = mockk<SearchBooksToAddUseCase>()
    private val mockBackendApi = mockk<BackendApi>(relaxed = true)
    private val mockUserPrefs = mockk<UserPreferences>()
    private val mockLibraryViewModel = mockk<LibraryViewModel>(relaxed = true)

    @Test
    fun whenSearchFails_ShowErrorMessage() {

        val errorMessage = "Check your internet connection"
        every { mockUseCase(title = "Harry Potter", authorName = "") } returns flowOf(
            Resource.Loading(),
            Resource.Error(errorMessage)
        )

        val viewModel = BookAddingViewModel(mockUseCase, mockBackendApi, mockUserPrefs)

        composeTestRule.setContent {
            BookifyAppTheme {
                BookSearchScreen(rememberNavController(), mockLibraryViewModel, viewModel)
            }
        }

        composeTestRule.onNodeWithText("Title").performTextInput("Harry Potter")
        composeTestRule.onNodeWithText("Search").performClick()

        composeTestRule.onNodeWithText(errorMessage).assertIsDisplayed()
    }

    @Test
    fun whenAddBookFails_ShowErrorToast() {

        val book = Book(listOf("Rowling"), "/works/123", "Harry Potter", "")

        every { mockUseCase(title = "Harry", authorName = "") } returns flowOf(
            Resource.Success(listOf(book))
        )

        every { mockUserPrefs.sqlUserIdFlow } returns flowOf(101)
        coEvery { mockBackendApi.addOrGetBook(any()) } throws IOException("Server down")

        val viewModel = BookAddingViewModel(mockUseCase, mockBackendApi, mockUserPrefs)

        composeTestRule.setContent {
            BookifyAppTheme {
                BookSearchScreen(rememberNavController(), mockLibraryViewModel, viewModel)
            }
        }

        composeTestRule.onNodeWithText("Title").performTextInput("Harry")
        composeTestRule.onNodeWithText("Search").performClick()

        composeTestRule.onAllNodesWithText("Harry Potter").onLast().performClick()


        val latestToastText = ShadowToast.getTextOfLatestToast()

        Assert.assertEquals("Error adding book", latestToastText)
    }
}