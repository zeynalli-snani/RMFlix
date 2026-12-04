package com.sanani.rmflix.presentation.reducer

import com.sanani.rmflix.domain.model.AccountFieldDomainModel
import com.sanani.rmflix.domain.model.LoginResultDomainModel
import com.sanani.rmflix.presentation.screen.login.LoginFormError
import com.sanani.rmflix.presentation.screen.login.LoginState

class LoginReducer {

    fun onEmailChanged(state: LoginState, value: String): LoginState =
        state.copy(email = value, fieldErrors = state.fieldErrors - AccountFieldDomainModel.Email, formError = null)

    fun onPasswordChanged(state: LoginState, value: String): LoginState =
        state.copy(password = value, fieldErrors = state.fieldErrors - AccountFieldDomainModel.Password, formError = null)

    fun onSubmitting(state: LoginState): LoginState = state.copy(isSubmitting = true, formError = null)

    fun onLoginResult(state: LoginState, result: LoginResultDomainModel): LoginState = when (result) {
        // stays submitting while the main activity opens so a second tap does nothing
        LoginResultDomainModel.Success -> state.copy(password = "", fieldErrors = emptyMap())
        is LoginResultDomainModel.Invalid -> state.copy(isSubmitting = false, fieldErrors = result.errors)
        LoginResultDomainModel.WrongCredentials ->
            state.copy(isSubmitting = false, fieldErrors = emptyMap(), formError = LoginFormError.WrongCredentials)
        LoginResultDomainModel.Failed -> state.copy(isSubmitting = false, formError = LoginFormError.Failed)
    }
}
