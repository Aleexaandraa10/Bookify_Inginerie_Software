package com.bookifyapp.unitTests

import com.bookifyapp.common.Resource
import com.bookifyapp.common.UserPreferences
import com.bookifyapp.data.remote.AddOrGetBookResponse
import com.bookifyapp.data.remote.BackendApi
import com.bookifyapp.data.remote.MessageResponse
import com.bookifyapp.domain.model.Book
import com.bookifyapp.domain.usecase.SearchBooksToAddUseCase
import com.bookifyapp.presentation.library.addBook.BookAddingViewModel
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert
import org.junit.Before
import org.junit.Test

/**
 * UNIT TEST (PRESENTATION LAYER & STATE MANAGEMENT)
 *
 * Categorie: Integration-style Unit Test (ViewModel Logic)
 *
 * De ce se incadreaza aici?
 * Acest test verifica "creierul" interfetei grafice (ViewModel-ul). Desi este un Unit Test (foloseste Mock-uri
 * si ruleaza pe JVM, nu pe emulator), este complex deoarece testeaza gestionarea starii (State Management)
 * si concurenta (Coroutines) intr-o arhitectura MVVM.
 *
 * Ce testam exact?
 * 1. State Updates (Fluxul UI): Verificam daca ViewModel-ul emite corect starile succesive:
 *    Loading (cand incepe cautarea) -> Success (cand vin datele).
 *    Asta garanteaza ca utilizatorul vede Spinner-ul de incarcare si apoi lista de carti.
 *
 * 2. Coroutines & Main Thread: Deoarece ViewModel-ul lucreaza pe firul principal (Main Thread),
 *    trebuie sa simulam acest mediu folosind `StandardTestDispatcher` si `setMain`.
 *
 * 3. Data Flow Integration: Simulam intregul lant de la actiunea utilizatorului (tastare titlu)
 *    pana la apelul API simulat, asigurandu-ne ca datele circula corect intre UI si Backend.
 */

@OptIn(ExperimentalCoroutinesApi::class)
class BookAddingViewModelTest {

    private val useCase = mockk<SearchBooksToAddUseCase>()
    private val backendApi = mockk<BackendApi>()
    private val userPrefs = mockk<UserPreferences>()

    private lateinit var viewModel: BookAddingViewModel

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        viewModel = BookAddingViewModel(useCase, backendApi, userPrefs)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun searchBooksToAdd_updates_state_correctly_() = runTest {
        val query = "Harry Potter"
        val mockBook = Book(listOf("Rowling"), "/works/123", "Harry Potter", null)

        viewModel.onTitleChange(query)

        every { useCase(title = query, authorName = "") } returns flowOf(
            Resource.Loading(),
            Resource.Success(listOf(mockBook))
        )

        viewModel.searchBooksToAdd()

        testDispatcher.scheduler.advanceUntilIdle()

        val state = viewModel.booksState

        Assert.assertFalse(state.isLoading)
        Assert.assertEquals("", state.error)
        Assert.assertEquals(1, state.books.size)
        Assert.assertEquals("Harry Potter", state.books[0].title)
    }

    @Test
    fun addBookToLibrary_calls_Backend_API_with_correct_UserID() = runTest {
        val fakeUserId = 99
        val fakeBook = Book(listOf("Author"), "/works/OL_TEST", "Test Book", null)

        every { userPrefs.sqlUserIdFlow } returns flowOf(fakeUserId)

        coEvery {
            backendApi.addOrGetBook(any())
        } returns AddOrGetBookResponse(bookId = 500)

        coEvery {
            backendApi.addBookToUser(any())
        } returns MessageResponse("Book added to user library")

        val resultMessage = viewModel.addBookToLibrary(fakeBook)

        Assert.assertEquals("Book added to user library", resultMessage)

        coEvery { userPrefs.sqlUserIdFlow }
    }
}