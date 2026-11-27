package com.sanani.rmflix.presentation.auth.register

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sanani.rmflix.domain.interactor.AuthInteractor
import com.sanani.rmflix.domain.model.RegistrationResultDomainModel
import com.sanani.rmflix.presentation.mapper.toFormDomainModel
import com.sanani.rmflix.presentation.reducer.RegisterReducer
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
class RegisterViewModel @Inject constructor(
    private val authInteractor: AuthInteractor,
    private val reducer: RegisterReducer,
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterState())
    val state: StateFlow<RegisterState> = _state.asStateFlow()

    private val _effects = MutableSharedFlow<RegisterEffect>(extraBufferCapacity = 1)
    val effects: SharedFlow<RegisterEffect> = _effects.asSharedFlow()

    fun onAction(action: RegisterAction) {
        when (action) {
            is RegisterAction.NameChanged -> _state.update { reducer.onNameChanged(it, action.value) }
            is RegisterAction.SurnameChanged -> _state.update { reducer.onSurnameChanged(it, action.value) }
            is RegisterAction.AgeChanged -> _state.update { reducer.onAgeChanged(it, action.value) }
            is RegisterAction.EmailChanged -> _state.update { reducer.onEmailChanged(it, action.value) }
            is RegisterAction.PasswordChanged -> _state.update { reducer.onPasswordChanged(it, action.value) }
            RegisterAction.SubmitClicked -> handleSubmit()
        }
    }

    private fun handleSubmit() {
        if (!_state.value.canSubmit) return
        _state.update(reducer::onSubmitting)
        val form = _state.value.toFormDomainModel()

        viewModelScope.launch {
            val result = authInteractor.register(form)
            _state.update { reducer.onRegistrationResult(it, result) }
            if (result == RegistrationResultDomainModel.Success) _effects.emit(RegisterEffect.NavigateToLogin)
        }
    }
}
