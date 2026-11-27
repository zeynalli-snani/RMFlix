package com.sanani.rmflix.presentation.reducer

import com.sanani.rmflix.domain.model.AccountFieldDomainModel
import com.sanani.rmflix.domain.model.RegistrationResultDomainModel
import com.sanani.rmflix.presentation.auth.register.RegisterFormError
import com.sanani.rmflix.presentation.auth.register.RegisterState

class RegisterReducer {

    // editing a field clears its own message and the form message
    fun onNameChanged(state: RegisterState, value: String): RegisterState =
        state.copy(name = value, fieldErrors = state.fieldErrors - AccountFieldDomainModel.Name, formError = null)

    fun onSurnameChanged(state: RegisterState, value: String): RegisterState =
        state.copy(surname = value, fieldErrors = state.fieldErrors - AccountFieldDomainModel.Surname, formError = null)

    fun onAgeChanged(state: RegisterState, value: String): RegisterState =
        state.copy(age = value, fieldErrors = state.fieldErrors - AccountFieldDomainModel.Age, formError = null)

    fun onEmailChanged(state: RegisterState, value: String): RegisterState =
        state.copy(email = value, fieldErrors = state.fieldErrors - AccountFieldDomainModel.Email, formError = null)

    fun onPasswordChanged(state: RegisterState, value: String): RegisterState =
        state.copy(password = value, fieldErrors = state.fieldErrors - AccountFieldDomainModel.Password, formError = null)

    fun onSubmitting(state: RegisterState): RegisterState = state.copy(isSubmitting = true, formError = null)

    fun onRegistrationResult(state: RegisterState, result: RegistrationResultDomainModel): RegisterState = when (result) {
        RegistrationResultDomainModel.Success -> state.copy(isSubmitting = false, password = "", fieldErrors = emptyMap())
        is RegistrationResultDomainModel.Invalid -> state.copy(isSubmitting = false, fieldErrors = result.errors)
        RegistrationResultDomainModel.AccountAlreadyExists ->
            state.copy(isSubmitting = false, fieldErrors = emptyMap(), formError = RegisterFormError.AccountAlreadyExists)
        // the typed values stay so the user can simply try again
        RegistrationResultDomainModel.SaveFailed -> state.copy(isSubmitting = false, formError = RegisterFormError.SaveFailed)
    }
}
