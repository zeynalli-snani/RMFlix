package com.sanani.rmflix.presentation.reducer

import com.sanani.rmflix.domain.model.AccountFieldDomainModel
import com.sanani.rmflix.domain.model.RegistrationResultDomainModel
import com.sanani.rmflix.presentation.screen.registration.RegistrationFormError
import com.sanani.rmflix.presentation.screen.registration.RegistrationState

class RegistrationReducer {

    // editing a field clears its own message and the form message
    fun onNameChanged(state: RegistrationState, value: String): RegistrationState =
        state.copy(name = value, fieldErrors = state.fieldErrors - AccountFieldDomainModel.Name, formError = null)

    fun onSurnameChanged(state: RegistrationState, value: String): RegistrationState =
        state.copy(surname = value, fieldErrors = state.fieldErrors - AccountFieldDomainModel.Surname, formError = null)

    fun onAgeChanged(state: RegistrationState, value: String): RegistrationState =
        state.copy(age = value, fieldErrors = state.fieldErrors - AccountFieldDomainModel.Age, formError = null)

    fun onEmailChanged(state: RegistrationState, value: String): RegistrationState =
        state.copy(email = value, fieldErrors = state.fieldErrors - AccountFieldDomainModel.Email, formError = null)

    fun onPasswordChanged(state: RegistrationState, value: String): RegistrationState =
        state.copy(password = value, fieldErrors = state.fieldErrors - AccountFieldDomainModel.Password, formError = null)

    fun onSubmitting(state: RegistrationState): RegistrationState = state.copy(isSubmitting = true, formError = null)

    fun onRegistrationResult(state: RegistrationState, result: RegistrationResultDomainModel): RegistrationState = when (result) {
        RegistrationResultDomainModel.Success -> state.copy(isSubmitting = false, password = "", fieldErrors = emptyMap())
        is RegistrationResultDomainModel.Invalid -> state.copy(isSubmitting = false, fieldErrors = result.errors)
        RegistrationResultDomainModel.AccountAlreadyExists ->
            state.copy(isSubmitting = false, fieldErrors = emptyMap(), formError = RegistrationFormError.AccountAlreadyExists)
        // the typed values stay so the user can simply try again
        RegistrationResultDomainModel.SaveFailed -> state.copy(isSubmitting = false, formError = RegistrationFormError.SaveFailed)
    }
}
