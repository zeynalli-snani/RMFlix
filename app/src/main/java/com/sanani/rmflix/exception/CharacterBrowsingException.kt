package com.sanani.rmflix.exception

import com.sanani.rmflix.domain.model.PageCursorDomainModel

// keeps the failed page so the user can retry exactly that page
class CharacterBrowsingException(
    val failedCursor: PageCursorDomainModel,
    override val cause: NetworkException,
) : Exception("could not load ${failedCursor.status} page ${failedCursor.page}", cause)
