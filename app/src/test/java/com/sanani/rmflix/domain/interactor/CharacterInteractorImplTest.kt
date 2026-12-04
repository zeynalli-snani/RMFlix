package com.sanani.rmflix.domain.interactor

import com.sanani.rmflix.domain.model.CharacterStatusDomainModel
import com.sanani.rmflix.domain.model.CharacterStatusDomainModel.Alive
import com.sanani.rmflix.domain.model.CharacterStatusDomainModel.Dead
import com.sanani.rmflix.domain.model.CharacterStatusDomainModel.Unknown
import com.sanani.rmflix.domain.model.PageCursorDomainModel
import com.sanani.rmflix.domain.model.StatusFilterDomainModel
import com.sanani.rmflix.domain.model.StatusOrderDomainModel
import com.sanani.rmflix.domain.model.StatusPageDomainModel
import com.sanani.rmflix.domain.repository.CharacterRepository
import com.sanani.rmflix.exception.CharacterBrowsingException
import com.sanani.rmflix.exception.NetworkException
import com.sanani.rmflix.fake.TestData
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CharacterInteractorImplTest {

    // pages keyed by status and page number, missing keys fail with a connection error
    private class FakeCharacterRepository(private val pages: Map<PageCursorDomainModel, StatusPageDomainModel>) : CharacterRepository {
        val requested = mutableListOf<PageCursorDomainModel>()

        override suspend fun getStatusPage(name: String, cursor: PageCursorDomainModel): StatusPageDomainModel {
            requested += cursor
            return pages[cursor] ?: throw CharacterBrowsingException(cursor, NetworkException.Connection())
        }
    }

    private fun page(vararg ids: Int, status: CharacterStatusDomainModel, hasNext: Boolean) =
        StatusPageDomainModel(ids.map { TestData.character(it, status) }, hasNext)

    // checking every filter and order combination starts on the right status group
    @Test
    fun firstCursorFollowsFilterAndOrder() {
        val interactor = CharacterInteractorImpl(FakeCharacterRepository(emptyMap()))

        assertEquals(Alive, interactor.firstCursor(StatusFilterDomainModel.All, StatusOrderDomainModel.AliveFirst).status)
        assertEquals(Dead, interactor.firstCursor(StatusFilterDomainModel.All, StatusOrderDomainModel.DeadFirst).status)
        StatusOrderDomainModel.entries.forEach { order ->
            assertEquals(Alive, interactor.firstCursor(StatusFilterDomainModel.Alive, order).status)
            assertEquals(Dead, interactor.firstCursor(StatusFilterDomainModel.Dead, order).status)
        }
    }

    @Test
    fun finishesOneStatusGroupBeforeTheNext() = runTest {
        val repository = FakeCharacterRepository(
            mapOf(
                PageCursorDomainModel(Dead, 1) to page(1, 2, status = Dead, hasNext = true),
                PageCursorDomainModel(Dead, 2) to page(3, status = Dead, hasNext = false),
                PageCursorDomainModel(Alive, 1) to page(4, status = Alive, hasNext = false),
                PageCursorDomainModel(Unknown, 1) to page(5, status = Unknown, hasNext = false),
            ),
        )
        val interactor = CharacterInteractorImpl(repository)

        val ids = mutableListOf<Int>()
        var cursor: PageCursorDomainModel? = interactor.firstCursor(StatusFilterDomainModel.All, StatusOrderDomainModel.DeadFirst)
        while (cursor != null) {
            val result = interactor.loadPage("rick", StatusFilterDomainModel.All, StatusOrderDomainModel.DeadFirst, cursor).getOrThrow()
            ids += result.characters.map { it.id }
            cursor = result.nextCursor
        }

        assertEquals(listOf(1, 2, 3, 4, 5), ids)
        assertEquals(
            listOf(PageCursorDomainModel(Dead, 1), PageCursorDomainModel(Dead, 2), PageCursorDomainModel(Alive, 1), PageCursorDomainModel(Unknown, 1)),
            repository.requested,
        )
    }

    @Test
    fun emptyGroupsAreSkipped() = runTest {
        val repository = FakeCharacterRepository(
            mapOf(
                PageCursorDomainModel(Alive, 1) to page(status = Alive, hasNext = false),
                PageCursorDomainModel(Dead, 1) to page(7, status = Dead, hasNext = false),
                PageCursorDomainModel(Unknown, 1) to page(status = Unknown, hasNext = false),
            ),
        )
        val interactor = CharacterInteractorImpl(repository)

        val result = interactor.loadPage("", StatusFilterDomainModel.All, StatusOrderDomainModel.AliveFirst, PageCursorDomainModel(Alive, 1)).getOrThrow()

        assertEquals(listOf(7), result.characters.map { it.id })
        assertEquals(PageCursorDomainModel(Unknown, 1), result.nextCursor)
    }

    @Test
    fun singleStatusFilterStopsAfterItsGroup() = runTest {
        val interactor = CharacterInteractorImpl(FakeCharacterRepository(mapOf(PageCursorDomainModel(Dead, 1) to page(1, status = Dead, hasNext = false))))

        val result = interactor.loadPage("", StatusFilterDomainModel.Dead, StatusOrderDomainModel.AliveFirst, PageCursorDomainModel(Dead, 1)).getOrThrow()

        assertNull(result.nextCursor)
    }

    @Test
    fun failureCarriesTheFailedPage() = runTest {
        val interactor = CharacterInteractorImpl(FakeCharacterRepository(mapOf(PageCursorDomainModel(Alive, 1) to page(status = Alive, hasNext = false))))

        val error = interactor.loadPage("", StatusFilterDomainModel.All, StatusOrderDomainModel.AliveFirst, PageCursorDomainModel(Alive, 1))
            .exceptionOrNull() as CharacterBrowsingException

        assertEquals(PageCursorDomainModel(Dead, 1), error.failedCursor)
    }
}
