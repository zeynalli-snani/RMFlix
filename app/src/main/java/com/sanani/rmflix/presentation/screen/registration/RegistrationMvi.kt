package com.sanani.rmflix.presentation.screen.registration

import com.sanani.rmflix.domain.model.AccountFieldDomainModel
import com.sanani.rmflix.domain.model.ValidationErrorDomainModel

data class RegistrationState(
    val name: String = "",
    val surname: String = "",
    val age: String = "",
    val email: String = "",
    val password: String = "",
    val fieldErrors: Map<AccountFieldDomainModel, ValidationErrorDomainModel> = emptyMap(),
    val formError: RegistrationFormError? = null,
    val isSubmitting: Boolean = false,
) {
    val canSubmit: Boolean get() = !isSubmitting
}

enum class RegistrationFormError { AccountAlreadyExists, SaveFailed }

sealed interface RegistrationAction {
    data class NameChanged(val value: String) : RegistrationAction
    data class SurnameChanged(val value: String) : RegistrationAction
    data class AgeChanged(val value: String) : RegistrationAction
    data class EmailChanged(val value: String) : RegistrationAction
    data class PasswordChanged(val value: String) : RegistrationAction
    data object SubmitClicked : RegistrationAction
}

sealed interface RegistrationEffect {
    data object NavigateToLogin : RegistrationEffect
}
