package com.sanani.rmflix.domain.model

// points at one page of one status group
data class PageCursorDomainModel(
    val status: CharacterStatusDomainModel,
    val page: Int,
)
