package com.sanani.rmflix.presentation.model

import com.sanani.rmflix.domain.model.CharacterStatusDomainModel

// null values are shown with a readable fallback
data class CharacterDetailsUiModel(
    val id: Int,
    val name: String,
    val imageUrl: String?,
    val status: CharacterStatusDomainModel,
    val species: String?,
    val gender: String?,
    val origin: String?,
    val location: String?,
)
