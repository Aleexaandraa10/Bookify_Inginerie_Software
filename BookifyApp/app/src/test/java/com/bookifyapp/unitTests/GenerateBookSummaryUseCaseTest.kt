package com.bookifyapp.unitTests

import com.bookifyapp.common.Resource
import com.bookifyapp.data.dto.userbooks.BookDto
import com.bookifyapp.domain.repository.OpenLibraryRepository
import com.bookifyapp.domain.repository.SummaryRepository
import com.bookifyapp.domain.usecase.GenerateBookSummaryUseCase
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Test
import java.io.IOException

/**
 * UNIT TEST - BUSINESS LOGIC (DOMAIN LAYER)
 *
 * Categorie: Unit Test (Logic & Orchestration)
 *
 * De ce se incadreaza aici?
 * Acest test verifica "creierul" unei functionalitati specifice (UseCase-ul), izolat complet de restul sistemului.
 * Nu ne intereseaza daca serverul raspunde real sau daca UI-ul afiseaza datele, ci doar daca logica de
 * coordonare dintre sursele de date este corecta. Folosim Mock-uri (`mockk`) pentru a simula dependentele.
 *
 * Ce testam exact?
 * 1. Asynchronous Flow Orchestration: Verificam daca UseCase-ul apeleaza corect si in ordinea logica cele 3 metode necesare:
 *    Cauta cartea -> Ia descrierea -> Genereaza rezumatul AI.
 *
 * 2. State Emission: Validam fluxul de date (`Flow`): asiguram ca se emite starea `Loading` la inceput
 *    si `Success` (cu datele corecte) la final.
 *
 * 3. Error Handling: Verificam comportamentul defensiv. Daca un API esueaza (ex: IOException),
 *    UseCase-ul trebuie sa prinda eroarea si sa emita o stare `Resource.Error` cu un mesaj prietenos, nu sa crape aplicatia.
 */
class GenerateBookSummaryUseCaseTest {

    private val openLibraryRepository = mockk<OpenLibraryRepository>()
    private val summaryRepository = mockk<SummaryRepository>()

    private val useCase = GenerateBookSummaryUseCase(openLibraryRepository, summaryRepository)

    @Test
    fun invoke_emits_Loading_AND_THEN_Success_when_all_APIs_respond_correctly()= runTest {
        val searchTitle = "Dune"
        val searchAuthor = "Herbert"
        val foundWorkKey = "/works/OL123"
        val bookDescription = "A sci-fi masterpiece about sand and worms."
        val aiGeneratedSummary = "* Bullet 1\n* Bullet 2\nIdeal for readers who like sci-fi."


        coEvery {
            openLibraryRepository.searchBooks(title = searchTitle, authorName = searchAuthor)
        } returns listOf(
            BookDto(key = foundWorkKey, title = "Dune", authorName = listOf("Frank Herbert"))
        )

        coEvery {
            openLibraryRepository.getBookDescription(foundWorkKey)
        } returns bookDescription

        coEvery {
            summaryRepository.generateSummary(searchTitle, searchAuthor, bookDescription)
        } returns aiGeneratedSummary

        val results = useCase(searchTitle, searchAuthor).toList()

        Assert.assertEquals("Should emit 2 states (Loading, then Success)", 2, results.size)

        Assert.assertTrue("First emission should be Loading", results[0] is Resource.Loading)

        val successState = results[1]
        Assert.assertTrue("Second emission should be Success", successState is Resource.Success)

        Assert.assertEquals(aiGeneratedSummary, successState.data)

        coVerify(exactly = 1) { openLibraryRepository.searchBooks(searchTitle, searchAuthor) }
        coVerify(exactly = 1) { openLibraryRepository.getBookDescription(foundWorkKey) }
        coVerify(exactly = 1) { summaryRepository.generateSummary(searchTitle, searchAuthor, bookDescription) }
    }

    @Test
    fun invoke_emits_Error_when_network_fails() = runTest {
        coEvery {
            openLibraryRepository.searchBooks(any(), any())
        } throws IOException("No internet connection")

        val results = useCase("Any", "Any").toList()

        Assert.assertTrue(results[0] is Resource.Loading)
        Assert.assertTrue(results[1] is Resource.Error)

        val errorState = results[1] as Resource.Error
        Assert.assertEquals("Couldn't reach server. Check your internet connection.", errorState.message)
    }
}