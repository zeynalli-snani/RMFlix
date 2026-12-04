package com.sanani.rmflix.presentation.mapper

import androidx.annotation.StringRes
import com.sanani.rmflix.R
import com.sanani.rmflix.domain.model.CharacterDomainModel
import com.sanani.rmflix.domain.model.CharacterStatusDomainModel
import com.sanani.rmflix.presentation.screen.home.CharacterUiModel

fun CharacterDomainModel.toUiModel(): CharacterUiModel = CharacterUiModel(
    id = id,
    name = name,
    imageUrl = imageUrl?.takeIf { it.isNotBlank() },
    status = status,
    species = species.orMissing(),
    gender = gender.orMissing(),
    origin = origin.orMissing(),
    location = location.orMissing(),
)

@StringRes
fun CharacterStatusDomainModel.toLabelRes(): Int = when (this) {
    CharacterStatusDomainModel.Alive -> R.string.status_alive
    CharacterStatusDomainModel.Dead -> R.string.status_dead
    CharacterStatusDomainModel.Unknown -> R.string.status_unknown
}

// the api uses blank or "unknown" when it has no value
private fun String?.orMissing(): String? = this?.trim()?.takeUnless { it.isEmpty() || it.equals("unknown", ignoreCase = true) }
