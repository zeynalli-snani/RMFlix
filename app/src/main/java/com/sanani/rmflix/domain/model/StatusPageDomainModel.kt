package com.sanani.rmflix.domain.model

// one api page inside a single status group
data class StatusPageDomainModel(
    val characters: List<CharacterDomainModel>,
    val hasNextPage: Boolean,
)
