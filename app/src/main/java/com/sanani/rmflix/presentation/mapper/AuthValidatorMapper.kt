package com.sanani.rmflix.presentation.mapper

import androidx.annotation.StringRes
import com.sanani.rmflix.R
import com.sanani.rmflix.domain.model.ValidationErrorDomainModel
import com.sanani.rmflix.presentation.screen.login.LoginFormError
import com.sanani.rmflix.presentation.screen.registration.RegistrationFormError

@StringRes
fun ValidationErrorDomainModel.toMessageRes(): Int = when (this) {
    ValidationErrorDomainModel.NameRequired -> R.string.error_name_required
    ValidationErrorDomainModel.SurnameRequired -> R.string.error_surname_required
    ValidationErrorDomainModel.InvalidAge -> R.string.error_invalid_age
    ValidationErrorDomainModel.InvalidEmail -> R.string.error_invalid_email
    ValidationErrorDomainModel.PasswordTooShort -> R.string.error_password_too_short
    ValidationErrorDomainModel.PasswordRequired -> R.string.error_password_required
}

@StringRes
fun RegistrationFormError.toMessageRes(): Int = when (this) {
    RegistrationFormError.AccountAlreadyExists -> R.string.error_account_exists
    RegistrationFormError.SaveFailed -> R.string.error_account_save_failed
}

@StringRes
fun LoginFormError.toMessageRes(): Int = when (this) {
    LoginFormError.WrongCredentials -> R.string.error_wrong_credentials
    LoginFormError.Failed -> R.string.error_login_failed
}
