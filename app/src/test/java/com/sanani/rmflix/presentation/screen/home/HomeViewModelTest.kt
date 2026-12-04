package com.sanani.rmflix.presentation.screen.home

import androidx.lifecycle.SavedStateHandle
import com.sanani.rmflix.domain.interactor.CharacterInteractor
import com.sanani.rmflix.domain.model.CharacterPageDomainModel
import com.sanani.rmflix.domain.model.CharacterStatusDomainModel
import com.sanani.rmflix.domain.model.PageCursorDomainModel
import com.sanani.rmflix.domain.model.StatusFilterDomainModel
import com.sanani.rmflix.domain.model.StatusOrderDomainModel
import com.sanani.rmflix.exception.CharacterBrowsingException
import com.sanani.rmflix.exception.NetworkException
import com.sanani.rmflix.fake.TestData
import com.sanani.rmflix.presentation.reducer.HomeReducer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private data class Request(
        val name: String,
        val filter: StatusFilterDomainModel,
        val order: StatusOrderDomainModel,
        val cursor: PageCursorDomainModel,
    )

    private class FakeCharacterInteractor : CharacterInteractor {
        val requests = mutableListOf<Request>()
        var respond: suspend (Request) -> CharacterPageDomainModel = { CharacterPageDomainModel(emptyList(), null) }

        override fun firstCursor(filter: StatusFilterDomainModel, order: StatusOrderDomainModel): PageCursorDomainModel {
            val status = when {
                filter == StatusFilterDomainModel.Dead || (filter == StatusFilterDomainModel.All && order == StatusOrderDomainModel.DeadFirst) ->
                    CharacterStatusDomainModel.Dead
                else -> CharacterStatusDomainModel.Alive
            }
            return PageCursorDomainModel(status, 1)
        }

        override suspend fun loadPage(
            name: String,
            filter: StatusFilterDomainModel,
            order: StatusOrderDomainModel,
            cursor: PageCursorDomainModel,
        ): Result<CharacterPageDomainModel> {
            val request = Request(name, filter, order, cursor)
            requests += request
            return runCatching { respond(request) }
        }
    }

    private val interactor = FakeCharacterInteractor()

    private fun createViewModel(savedState: Map<String, Any> = emptyMap()) =
        HomeViewModel(interactor, HomeReducer(), SavedStateHandle(savedState))

    @Test
    fun restoresQueryFilterAndOrderFromSavedState() = runTest(dispatcher) {
        val viewModel = createViewModel(
            mapOf(
                HomeViewModel.KEY_QUERY to "rick",
                HomeViewModel.KEY_FILTER to StatusFilterDomainModel.All,
                HomeViewModel.KEY_ORDER to StatusOrderDomainModel.DeadFirst,
            ),
        )
        advanceUntilIdle()

        assertEquals("rick", viewModel.state.value.query)
        assertEquals(
            Request("rick", StatusFilterDomainModel.All, StatusOrderDomainModel.DeadFirst, PageCursorDomainModel(CharacterStatusDomainModel.Dead, 1)),
            interactor.requests.single(),
        )
    }

    @Test
    fun typingIsDebouncedAndRepeatedQueriesAreIgnored() = runTest(dispatcher) {
        val viewModel = createViewModel()
        advanceUntilIdle()

        listOf("r", "ri", "ric", "rick").forEach {
            viewModel.onAction(HomeAction.QueryChanged(it))
            advanceTimeBy(100)
        }
        advanceUntilIdle()
        viewModel.onAction(HomeAction.QueryChanged("rick "))
        advanceUntilIdle()

        assertEquals(listOf("", "rick"), interactor.requests.map { it.name })
    }

    @Test
    fun obsoleteResultIsDiscardedWhenFilterChanges() = runTest(dispatcher) {
        interactor.respond = { request ->
            if (request.filter == StatusFilterDomainModel.All) delay(1_000)
            CharacterPageDomainModel(listOf(TestData.character(if (request.filter == StatusFilterDomainModel.All) 1 else 2)), null)
        }
        val viewModel = createViewModel()
        advanceTimeBy(10)

        viewModel.onAction(HomeAction.FilterSelected(StatusFilterDomainModel.Dead))
        advanceUntilIdle()

        assertEquals(listOf(2), viewModel.state.value.characters.map { it.id })
        assertEquals(StatusOrderDomainModel.AliveFirst, viewModel.state.value.order)
    }

    @Test
    fun loadMoreRunsOnceAndMergesById() = runTest(dispatcher) {
        val secondPage = PageCursorDomainModel(CharacterStatusDomainModel.Alive, 2)
        interactor.respond = { request ->
            if (request.cursor == secondPage) {
                delay(100)
                CharacterPageDomainModel(listOf(TestData.character(2), TestData.character(3)), null)
            } else {
                CharacterPageDomainModel(listOf(TestData.character(1), TestData.character(2)), secondPage)
            }
        }
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onAction(HomeAction.LoadMoreClicked)
        viewModel.onAction(HomeAction.LoadMoreClicked)
        advanceUntilIdle()

        assertEquals(1, interactor.requests.count { it.cursor == secondPage })
        assertEquals(listOf(1, 2, 3), viewModel.state.value.characters.map { it.id })
    }

    @Test
    fun failedPageKeepsCardsAndRetryRequestsThatPage() = runTest(dispatcher) {
        val failedPage = PageCursorDomainModel(CharacterStatusDomainModel.Dead, 1)
        var failNextPage = true
        interactor.respond = { request ->
            when {
                request.cursor.page == 1 && request.cursor.status == CharacterStatusDomainModel.Alive ->
                    CharacterPageDomainModel(listOf(TestData.character(1)), PageCursorDomainModel(CharacterStatusDomainModel.Alive, 2))
                failNextPage -> throw CharacterBrowsingException(failedPage, NetworkException.Connection())
                else -> CharacterPageDomainModel(listOf(TestData.character(9, CharacterStatusDomainModel.Dead)), null)
            }
        }
        val viewModel = createViewModel()
        advanceUntilIdle()

        viewModel.onAction(HomeAction.LoadMoreClicked)
        advanceUntilIdle()
        assertEquals(listOf(1), viewModel.state.value.characters.map { it.id })
        assertNotNull(viewModel.state.value.nextPageErrorRes)

        failNextPage = false
        viewModel.onAction(HomeAction.RetryNextPageClicked)
        advanceUntilIdle()

        assertEquals(failedPage, interactor.requests.last().cursor)
        assertEquals(listOf(1, 9), viewModel.state.value.characters.map { it.id })
    }

    @Test
    fun initialFailureCanBeRetried() = runTest(dispatcher) {
        var fail = true
        interactor.respond = {
            if (fail) throw CharacterBrowsingException(it.cursor, NetworkException.Timeout())
            CharacterPageDomainModel(listOf(TestData.character(1)), null)
        }
        val viewModel = createViewModel()
        advanceUntilIdle()
        assertNotNull(viewModel.state.value.initialErrorRes)

        fail = false
        viewModel.onAction(HomeAction.RetryClicked)
        advanceUntilIdle()

        assertEquals(listOf(1), viewModel.state.value.characters.map { it.id })
    }
}
