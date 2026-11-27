package com.sanani.rmflix.domain.repository

import com.sanani.rmflix.domain.model.PageCursorDomainModel
import com.sanani.rmflix.domain.model.StatusPageDomainModel

interface CharacterRepository {
    // throws CharacterBrowsingException carrying the failed cursor
    suspend fun getStatusPage(name: String, cursor: PageCursorDomainModel): StatusPageDomainModel
}
