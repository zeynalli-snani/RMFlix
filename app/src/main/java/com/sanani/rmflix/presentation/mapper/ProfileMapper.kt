package com.sanani.rmflix.presentation.mapper

import androidx.annotation.StringRes
import com.sanani.rmflix.R
import com.sanani.rmflix.domain.model.ProfileDomainModel
import com.sanani.rmflix.exception.ProfilePhotoException
import com.sanani.rmflix.presentation.screen.profile.ProfileUiModel

fun ProfileDomainModel.toUiModel(): ProfileUiModel = ProfileUiModel(
    name = name,
    surname = surname,
    age = age.toString(),
    email = email,
    password = password,
    photoPath = photoPath,
)

@StringRes
fun Throwable.toPhotoErrorRes(): Int = when (this) {
    is ProfilePhotoException.UnsupportedFormat -> R.string.error_photo_unsupported
    is ProfilePhotoException.TooLarge -> R.string.error_photo_too_large
    else -> R.string.error_photo_save_failed
}
