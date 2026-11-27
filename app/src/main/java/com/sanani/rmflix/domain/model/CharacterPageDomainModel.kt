package com.sanani.rmflix.domain.model

// a loaded page plus where browsing continues, null when everything is loaded
data class CharacterPageDomainModel(
    val characters: List<CharacterDomainModel>,
    val nextCursor: PageCursorDomainModel?,
)
