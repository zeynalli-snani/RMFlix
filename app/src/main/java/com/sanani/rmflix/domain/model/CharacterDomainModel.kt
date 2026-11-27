package com.sanani.rmflix.domain.model

data class CharacterDomainModel(
    val id: Int,
    val name: String,
    val status: CharacterStatusDomainModel,
    val species: String?,
    val gender: String?,
    val origin: String?,
    val location: String?,
    val imageUrl: String?,
)
