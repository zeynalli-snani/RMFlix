package com.sanani.rmflix.data.model

data class CharacterDataModel(
    val id: Int,
    val name: String,
    val status: String?,
    val species: String?,
    val gender: String?,
    val originName: String?,
    val locationName: String?,
    val imageUrl: String?,
)
