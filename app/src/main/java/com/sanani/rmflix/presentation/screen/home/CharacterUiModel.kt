package com.sanani.rmflix.presentation.screen.home

import com.sanani.rmflix.domain.model.CharacterStatusDomainModel

// what the details sheet shows, null values get a readable fallback
data class CharacterUiModel(
    val id: Int,
    val name: String,
    val imageUrl: String?,
    val status: CharacterStatusDomainModel,
    val species: String?,
    val gender: String?,
    val origin: String?,
    val location: String?,
)
