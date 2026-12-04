package com.sanani.rmflix.presentation.screen.login

import com.sanani.rmflix.domain.model.AccountFieldDomainModel
import com.sanani.rmflix.domain.model.ValidationErrorDomainModel

data class LoginState(
    val email: String = "",
    val password: String = "",
    val fieldErrors: Map<AccountFieldDomainModel, ValidationErrorDomainModel> = emptyMap(),
    val formError: LoginFormError? = null,
    val isSubmitting: Boolean = false,
) {
    val canSubmit: Boolean get() = !isSubmitting
}

enum class LoginFormError { WrongCredentials, Failed }

sealed interface LoginAction {
    data class EmailChanged(val value: String) : LoginAction
    data class PasswordChanged(val value: String) : LoginAction
    data object LogInClicked : LoginAction
    data object CreateAccountClicked : LoginAction
}

sealed interface LoginEffect {
    data object OpenMain : LoginEffect
    data object OpenRegistration : LoginEffect
}
