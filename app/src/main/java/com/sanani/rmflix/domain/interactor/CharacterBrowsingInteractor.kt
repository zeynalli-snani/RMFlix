package com.sanani.rmflix.domain.interactor

import com.sanani.rmflix.domain.model.CharacterPageDomainModel
import com.sanani.rmflix.domain.model.PageCursorDomainModel
import com.sanani.rmflix.domain.model.StatusFilterDomainModel
import com.sanani.rmflix.domain.model.StatusOrderDomainModel

interface CharacterBrowsingInteractor {
    fun firstCursor(filter: StatusFilterDomainModel, order: StatusOrderDomainModel): PageCursorDomainModel

    // failures are CharacterBrowsingException with the page that failed
    suspend fun loadPage(
        name: String,
        filter: StatusFilterDomainModel,
        order: StatusOrderDomainModel,
        cursor: PageCursorDomainModel,
    ): Result<CharacterPageDomainModel>
}
