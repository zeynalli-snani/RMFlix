package com.sanani.rmflix.data.model

// null values are left out of the request
data class CharacterQueryDataModel(
    val name: String?,
    val status: String?,
    val page: Int,
)
