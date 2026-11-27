package com.sanani.rmflix.presentation.mapper

import androidx.annotation.StringRes
import com.sanani.rmflix.R
import com.sanani.rmflix.domain.model.ValidationErrorDomainModel

@StringRes
fun ValidationErrorDomainModel.toMessageRes(): Int = when (this) {
    ValidationErrorDomainModel.NameRequired -> R.string.error_name_required
    ValidationErrorDomainModel.SurnameRequired -> R.string.error_surname_required
    ValidationErrorDomainModel.InvalidAge -> R.string.error_invalid_age
    ValidationErrorDomainModel.InvalidEmail -> R.string.error_invalid_email
    ValidationErrorDomainModel.PasswordTooShort -> R.string.error_password_too_short
    ValidationErrorDomainModel.PasswordRequired -> R.string.error_password_required
}
