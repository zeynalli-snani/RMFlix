package com.sanani.rmflix.presentation.reducer

import com.sanani.rmflix.R
import com.sanani.rmflix.domain.model.CharacterPageDomainModel
import com.sanani.rmflix.domain.model.CharacterStatusDomainModel
import com.sanani.rmflix.domain.model.PageCursorDomainModel
import com.sanani.rmflix.fake.TestData
import com.sanani.rmflix.presentation.main.home.HomeState
import com.sanani.rmflix.presentation.model.ErrorMessageUiModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeReducerTest {

    private val reducer = HomeReducer()
    private val cursor = PageCursorDomainModel(CharacterStatusDomainModel.Alive, 2)

    @Test
    fun nextPageIsMergedById() {
        val loaded = HomeState(characters = listOf(TestData.character(1), TestData.character(2)), nextCursor = cursor)

        val state = reducer.onNextPageLoaded(
            reducer.onNextPageLoading(loaded),
            CharacterPageDomainModel(listOf(TestData.character(2), TestData.character(3)), nextCursor = null),
        )

        assertEquals(listOf(1, 2, 3), state.characters.map { it.id })
        assertFalse(state.isNextPageLoading)
        assertFalse(state.canLoadMore)
    }

    @Test
    fun failedNextPageKeepsCardsAndRemembersCursor() {
        val loaded = HomeState(characters = listOf(TestData.character(1)), nextCursor = cursor)
        val error = ErrorMessageUiModel(R.string.error_connection)

        val state = reducer.onNextPageFailed(reducer.onNextPageLoading(loaded), error, cursor)

        assertEquals(listOf(1), state.characters.map { it.id })
        assertEquals(error, state.nextPageError)
        assertEquals(cursor, state.failedCursor)
        assertFalse(state.canLoadMore)
    }

    @Test
    fun newSearchClearsOldResults() {
        val loaded = HomeState(query = "rick", characters = listOf(TestData.character(1)), nextCursor = cursor)

        val state = reducer.onSearchStarted(loaded)

        assertTrue(state.characters.isEmpty())
        assertTrue(state.isInitialLoading)
        assertEquals("rick", state.query)
    }

    @Test
    fun emptyOnlyAfterLoadingFinished() {
        val searching = reducer.onSearchStarted(HomeState())
        assertFalse(searching.isEmpty)
        assertTrue(reducer.onFirstPageLoaded(searching, CharacterPageDomainModel(emptyList(), null)).isEmpty)
    }
}
