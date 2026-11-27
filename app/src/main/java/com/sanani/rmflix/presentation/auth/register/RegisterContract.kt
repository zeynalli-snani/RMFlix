package com.sanani.rmflix.presentation.auth.register

import com.sanani.rmflix.domain.model.AccountFieldDomainModel
import com.sanani.rmflix.domain.model.ValidationErrorDomainModel

data class RegisterState(
    val name: String = "",
    val surname: String = "",
    val age: String = "",
    val email: String = "",
    val password: String = "",
    val fieldErrors: Map<AccountFieldDomainModel, ValidationErrorDomainModel> = emptyMap(),
    val formError: RegisterFormError? = null,
    val isSubmitting: Boolean = false,
) {
    val canSubmit: Boolean get() = !isSubmitting
}

enum class RegisterFormError { AccountAlreadyExists, SaveFailed }

sealed interface RegisterAction {
    data class NameChanged(val value: String) : RegisterAction
    data class SurnameChanged(val value: String) : RegisterAction
    data class AgeChanged(val value: String) : RegisterAction
    data class EmailChanged(val value: String) : RegisterAction
    data class PasswordChanged(val value: String) : RegisterAction
    data object SubmitClicked : RegisterAction
}

sealed interface RegisterEffect {
    data object NavigateToLogin : RegisterEffect
}
