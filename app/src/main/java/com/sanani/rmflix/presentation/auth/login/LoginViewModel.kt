package com.sanani.rmflix.presentation.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sanani.rmflix.domain.interactor.AuthInteractor
import com.sanani.rmflix.domain.model.LoginResultDomainModel
import com.sanani.rmflix.presentation.reducer.LoginReducer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val authInteractor: AuthInteractor,
    private val reducer: LoginReducer,
) : ViewModel() {

    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    private val _effects = MutableSharedFlow<LoginEffect>(extraBufferCapacity = 1)
    val effects: SharedFlow<LoginEffect> = _effects.asSharedFlow()

    fun onAction(action: LoginAction) {
        when (action) {
            is LoginAction.EmailChanged -> _state.update { reducer.onEmailChanged(it, action.value) }
            is LoginAction.PasswordChanged -> _state.update { reducer.onPasswordChanged(it, action.value) }
            LoginAction.LogInClicked -> handleLogIn()
            LoginAction.CreateAccountClicked -> handleCreateAccount()
        }
    }

    private fun handleLogIn() {
        if (!_state.value.canSubmit) return
        _state.update(reducer::onSubmitting)
        val email = _state.value.email
        val password = _state.value.password

        viewModelScope.launch {
            val result = authInteractor.logIn(email, password)
            _state.update { reducer.onLoginResult(it, result) }
            if (result == LoginResultDomainModel.Success) _effects.emit(LoginEffect.OpenMain)
        }
    }

    private fun handleCreateAccount() {
        _effects.tryEmit(LoginEffect.OpenRegistration)
    }
}
