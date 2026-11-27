package com.sanani.rmflix.presentation.reducer

import com.sanani.rmflix.domain.model.CharacterPageDomainModel
import com.sanani.rmflix.domain.model.PageCursorDomainModel
import com.sanani.rmflix.domain.model.StatusFilterDomainModel
import com.sanani.rmflix.domain.model.StatusOrderDomainModel
import com.sanani.rmflix.presentation.main.home.HomeState
import com.sanani.rmflix.presentation.model.CharacterDetailsUiModel
import com.sanani.rmflix.presentation.model.ErrorMessageUiModel

class HomeReducer {

    fun initialState(query: String, filter: StatusFilterDomainModel, order: StatusOrderDomainModel): HomeState =
        HomeState(query = query, filter = filter, order = order, isInitialLoading = true)

    fun onQueryChanged(state: HomeState, query: String): HomeState = state.copy(query = query)

    fun onFilterChanged(state: HomeState, filter: StatusFilterDomainModel): HomeState = state.copy(filter = filter)

    fun onOrderChanged(state: HomeState, order: StatusOrderDomainModel): HomeState = state.copy(order = order)

    // a new query, filter or order throws away the old results
    fun onSearchStarted(state: HomeState): HomeState = state.copy(
        characters = emptyList(),
        nextCursor = null,
        failedCursor = null,
        isInitialLoading = true,
        isNextPageLoading = false,
        initialError = null,
        nextPageError = null,
        selectedCharacter = null,
    )

    fun onFirstPageLoaded(state: HomeState, page: CharacterPageDomainModel): HomeState = state.copy(
        characters = page.characters.distinctBy { it.id },
        nextCursor = page.nextCursor,
        isInitialLoading = false,
    )

    fun onFirstPageFailed(state: HomeState, error: ErrorMessageUiModel, failedCursor: PageCursorDomainModel): HomeState =
        state.copy(isInitialLoading = false, initialError = error, failedCursor = failedCursor)

    fun onFirstPageRetrying(state: HomeState): HomeState = state.copy(isInitialLoading = true, initialError = null)

    fun onNextPageLoading(state: HomeState): HomeState = state.copy(isNextPageLoading = true, nextPageError = null)

    // pages are merged by id so a character never shows twice
    fun onNextPageLoaded(state: HomeState, page: CharacterPageDomainModel): HomeState = state.copy(
        characters = (state.characters + page.characters).distinctBy { it.id },
        nextCursor = page.nextCursor,
        failedCursor = null,
        isNextPageLoading = false,
    )

    // loaded cards stay, only the failed page is remembered for retry
    fun onNextPageFailed(state: HomeState, error: ErrorMessageUiModel, failedCursor: PageCursorDomainModel): HomeState =
        state.copy(isNextPageLoading = false, nextPageError = error, failedCursor = failedCursor)

    fun onCharacterSelected(state: HomeState, details: CharacterDetailsUiModel): HomeState = state.copy(selectedCharacter = details)

    fun onDetailsDismissed(state: HomeState): HomeState = state.copy(selectedCharacter = null)
}
