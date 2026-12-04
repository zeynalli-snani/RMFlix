package com.sanani.rmflix.presentation.screen.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sanani.rmflix.domain.interactor.CharacterInteractor
import com.sanani.rmflix.domain.model.PageCursorDomainModel
import com.sanani.rmflix.domain.model.StatusFilterDomainModel
import com.sanani.rmflix.domain.model.StatusOrderDomainModel
import com.sanani.rmflix.exception.CharacterBrowsingException
import com.sanani.rmflix.presentation.mapper.toMessageRes
import com.sanani.rmflix.presentation.mapper.toQueryInput
import com.sanani.rmflix.presentation.mapper.toSearchQuery
import com.sanani.rmflix.presentation.mapper.toUiModel
import com.sanani.rmflix.presentation.reducer.HomeReducer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val characterInteractor: CharacterInteractor,
    private val reducer: HomeReducer,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val _state = MutableStateFlow(
        reducer.initialState(
            query = savedStateHandle[KEY_QUERY] ?: "",
            filter = savedStateHandle[KEY_FILTER] ?: StatusFilterDomainModel.All,
            order = savedStateHandle[KEY_ORDER] ?: StatusOrderDomainModel.AliveFirst,
        ),
    )
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _effects = MutableSharedFlow<HomeEffect>(extraBufferCapacity = 1)
    val effects: SharedFlow<HomeEffect> = _effects.asSharedFlow()

    // results in the state always belong to this search
    private var activeSearch: HomeSearch? = null
    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            searchRequests().collect(::startSearch)
        }
    }

    fun onAction(action: HomeAction) {
        when (action) {
            is HomeAction.QueryChanged -> handleQueryChanged(action.query)
            is HomeAction.FilterSelected -> handleFilterSelected(action.filter)
            is HomeAction.OrderSelected -> handleOrderSelected(action.order)
            HomeAction.LoadMoreClicked -> handleLoadMore()
            HomeAction.RetryClicked -> handleRetry()
            HomeAction.RetryNextPageClicked -> handleRetryNextPage()
            is HomeAction.CharacterClicked -> handleCharacterClicked(action.characterId)
            HomeAction.DetailsDismissed -> _state.update(reducer::onDetailsDismissed)
        }
    }

    private fun handleQueryChanged(rawQuery: String) {
        val query = rawQuery.toQueryInput()
        _state.update { reducer.onQueryChanged(it, query) }
        savedStateHandle[KEY_QUERY] = query
    }

    private fun handleFilterSelected(filter: StatusFilterDomainModel) {
        _state.update { reducer.onFilterChanged(it, filter) }
        savedStateHandle[KEY_FILTER] = filter
    }

    private fun handleOrderSelected(order: StatusOrderDomainModel) {
        _state.update { reducer.onOrderChanged(it, order) }
        savedStateHandle[KEY_ORDER] = order
    }

    // typing is debounced, repeated queries are ignored, filter and order apply at once
    @OptIn(FlowPreview::class)
    private fun searchRequests(): Flow<HomeSearch> {
        val queryFlow = savedStateHandle.getStateFlow(KEY_QUERY, "")
        val debouncedQuery = queryFlow
            .debounce(SEARCH_DEBOUNCE_MILLIS)
            .onStart { emit(queryFlow.value) }
            .map { it.toSearchQuery() }
            .distinctUntilChanged()
        return combine(
            debouncedQuery,
            savedStateHandle.getStateFlow(KEY_FILTER, StatusFilterDomainModel.All),
            savedStateHandle.getStateFlow(KEY_ORDER, StatusOrderDomainModel.AliveFirst),
            ::HomeSearch,
        ).distinctUntilChanged()
    }

    // cancels whatever was loading for the old search
    private fun startSearch(search: HomeSearch) {
        loadJob?.cancel()
        activeSearch = search
        _state.update(reducer::onSearchStarted)
        _effects.tryEmit(HomeEffect.ScrollToTop)
        loadFirstPage(search, characterInteractor.firstCursor(search.filter, search.order))
    }

    private fun handleRetry() {
        val search = activeSearch ?: return
        if (loadJob?.isActive == true) return
        val cursor = _state.value.failedCursor ?: characterInteractor.firstCursor(search.filter, search.order)
        _state.update(reducer::onFirstPageRetrying)
        loadFirstPage(search, cursor)
    }

    private fun loadFirstPage(search: HomeSearch, cursor: PageCursorDomainModel) {
        loadJob = viewModelScope.launch {
            characterInteractor.loadPage(search.query, search.filter, search.order, cursor)
                .onSuccess { page ->
                    if (search == activeSearch) _state.update { reducer.onFirstPageLoaded(it, page) }
                }
                .onFailure { error ->
                    if (search == activeSearch) {
                        _state.update { reducer.onFirstPageFailed(it, error.toMessageRes(), error.failedCursorOr(cursor)) }
                    }
                }
        }
    }

    private fun handleLoadMore() {
        if (!_state.value.canLoadMore) return
        _state.value.nextCursor?.let(::loadNextPage)
    }

    private fun handleRetryNextPage() {
        _state.value.failedCursor?.let(::loadNextPage)
    }

    // one page request at a time, extra taps are ignored
    private fun loadNextPage(cursor: PageCursorDomainModel) {
        val search = activeSearch ?: return
        if (loadJob?.isActive == true) return
        _state.update(reducer::onNextPageLoading)

        loadJob = viewModelScope.launch {
            characterInteractor.loadPage(search.query, search.filter, search.order, cursor)
                .onSuccess { page ->
                    if (search == activeSearch) _state.update { reducer.onNextPageLoaded(it, page) }
                }
                .onFailure { error ->
                    if (search == activeSearch) {
                        _state.update { reducer.onNextPageFailed(it, error.toMessageRes(), error.failedCursorOr(cursor)) }
                    }
                }
        }
    }

    private fun handleCharacterClicked(characterId: Int) {
        val character = _state.value.characters.firstOrNull { it.id == characterId } ?: return
        _state.update { reducer.onCharacterSelected(it, character.toUiModel()) }
    }

    private fun Throwable.failedCursorOr(fallback: PageCursorDomainModel): PageCursorDomainModel =
        (this as? CharacterBrowsingException)?.failedCursor ?: fallback

    private data class HomeSearch(
        val query: String,
        val filter: StatusFilterDomainModel,
        val order: StatusOrderDomainModel,
    )

    companion object {
        const val KEY_QUERY = "home_query"
        const val KEY_FILTER = "home_filter"
        const val KEY_ORDER = "home_order"
        const val SEARCH_DEBOUNCE_MILLIS = 400L
    }
}
