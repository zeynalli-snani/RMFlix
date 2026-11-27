package com.sanani.rmflix.data.model

data class CharacterPageDataModel(
    val characters: List<CharacterDataModel>,
    val hasNextPage: Boolean,
)
