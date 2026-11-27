package com.sanani.rmflix.presentation.model

import androidx.annotation.StringRes

// null values are shown with a readable fallback
data class CharacterDetailsUiModel(
    val id: Int,
    val name: String,
    val imageUrl: String?,
    @StringRes val statusRes: Int,
    val species: String?,
    val gender: String?,
    val origin: String?,
    val location: String?,
)
