package com.sanani.rmflix.presentation.mapper

import androidx.annotation.StringRes
import com.sanani.rmflix.R
import com.sanani.rmflix.domain.model.CharacterDomainModel
import com.sanani.rmflix.domain.model.CharacterStatusDomainModel
import com.sanani.rmflix.domain.model.StatusFilterDomainModel
import com.sanani.rmflix.domain.model.StatusOrderDomainModel
import com.sanani.rmflix.presentation.model.CharacterDetailsUiModel

fun CharacterDomainModel.toDetailsUiModel(): CharacterDetailsUiModel = CharacterDetailsUiModel(
    id = id,
    name = name,
    imageUrl = imageUrl?.takeIf { it.isNotBlank() },
    statusRes = status.toLabelRes(),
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

@StringRes
fun StatusFilterDomainModel.toLabelRes(): Int = when (this) {
    StatusFilterDomainModel.All -> R.string.filter_all
    StatusFilterDomainModel.Alive -> R.string.filter_alive
    StatusFilterDomainModel.Dead -> R.string.filter_dead
}

@StringRes
fun StatusOrderDomainModel.toLabelRes(): Int = when (this) {
    StatusOrderDomainModel.AliveFirst -> R.string.order_alive_first
    StatusOrderDomainModel.DeadFirst -> R.string.order_dead_first
}

// the api uses blank or "unknown" when it has no value
private fun String?.orMissing(): String? = this?.trim()?.takeUnless { it.isEmpty() || it.equals("unknown", ignoreCase = true) }
