package com.sanani.rmflix.presentation.mapper

import com.sanani.rmflix.domain.model.ProfileDomainModel
import com.sanani.rmflix.presentation.screen.profile.ProfileUiModel

fun ProfileDomainModel.toUiModel(): ProfileUiModel = ProfileUiModel(
    name = name,
    surname = surname,
    age = age.toString(),
    email = email,
    password = password,
    photoPath = photoPath,
)
