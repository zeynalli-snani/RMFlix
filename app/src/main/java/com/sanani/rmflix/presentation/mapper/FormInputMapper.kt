package com.sanani.rmflix.presentation.mapper

import androidx.annotation.StringRes
import com.sanani.rmflix.R
import com.sanani.rmflix.domain.model.RegistrationFormDomainModel
import com.sanani.rmflix.presentation.auth.login.LoginFormError
import com.sanani.rmflix.presentation.auth.register.RegisterFormError
import com.sanani.rmflix.presentation.auth.register.RegisterState

// raw text goes to the domain unchanged, trimming and parsing happen there
fun RegisterState.toFormDomainModel(): RegistrationFormDomainModel = RegistrationFormDomainModel(
    name = name,
    surname = surname,
    age = age,
    email = email,
    password = password,
)

@StringRes
fun RegisterFormError.toMessageRes(): Int = when (this) {
    RegisterFormError.AccountAlreadyExists -> R.string.error_account_exists
    RegisterFormError.SaveFailed -> R.string.error_account_save_failed
}

@StringRes
fun LoginFormError.toMessageRes(): Int = when (this) {
    LoginFormError.WrongCredentials -> R.string.error_wrong_credentials
    LoginFormError.Failed -> R.string.error_login_failed
}
