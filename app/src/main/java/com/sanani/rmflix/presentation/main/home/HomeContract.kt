package com.sanani.rmflix.presentation.main.home

import com.sanani.rmflix.domain.model.CharacterDomainModel
import com.sanani.rmflix.domain.model.PageCursorDomainModel
import com.sanani.rmflix.domain.model.StatusFilterDomainModel
import com.sanani.rmflix.domain.model.StatusOrderDomainModel
import com.sanani.rmflix.presentation.model.CharacterDetailsUiModel
import com.sanani.rmflix.presentation.model.ErrorMessageUiModel

data class HomeState(
    val query: String = "",
    val filter: StatusFilterDomainModel = StatusFilterDomainModel.All,
    val order: StatusOrderDomainModel = StatusOrderDomainModel.AliveFirst,
    val characters: List<CharacterDomainModel> = emptyList(),
    val nextCursor: PageCursorDomainModel? = null,
    val failedCursor: PageCursorDomainModel? = null,
    val isInitialLoading: Boolean = false,
    val isNextPageLoading: Boolean = false,
    val initialError: ErrorMessageUiModel? = null,
    val nextPageError: ErrorMessageUiModel? = null,
    val selectedCharacter: CharacterDetailsUiModel? = null,
) {
    val isEmpty: Boolean get() = !isInitialLoading && initialError == null && characters.isEmpty()
    val canLoadMore: Boolean get() = nextCursor != null && !isInitialLoading && !isNextPageLoading && nextPageError == null
}

sealed interface HomeAction {
    data class QueryChanged(val query: String) : HomeAction
    data class FilterSelected(val filter: StatusFilterDomainModel) : HomeAction
    data class OrderSelected(val order: StatusOrderDomainModel) : HomeAction
    data object LoadMoreClicked : HomeAction
    data object RetryClicked : HomeAction
    data object RetryNextPageClicked : HomeAction
    data class CharacterClicked(val characterId: Int) : HomeAction
    data object DetailsDismissed : HomeAction
}

sealed interface HomeEffect {
    data object ScrollToTop : HomeEffect
}
