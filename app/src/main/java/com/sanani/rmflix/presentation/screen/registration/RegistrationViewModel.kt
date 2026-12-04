package com.sanani.rmflix.presentation.screen.registration

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sanani.rmflix.domain.interactor.Authenticator
import com.sanani.rmflix.domain.model.RegistrationResultDomainModel
import com.sanani.rmflix.presentation.mapper.toAgeInput
import com.sanani.rmflix.presentation.mapper.toEmailInput
import com.sanani.rmflix.presentation.mapper.toFormDomainModel
import com.sanani.rmflix.presentation.mapper.toNameInput
import com.sanani.rmflix.presentation.mapper.toPasswordInput
import com.sanani.rmflix.presentation.reducer.RegistrationReducer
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
class RegistrationViewModel @Inject constructor(
    private val authenticator: Authenticator,
    private val reducer: RegistrationReducer,
) : ViewModel() {

    private val _state = MutableStateFlow(RegistrationState())
    val state: StateFlow<RegistrationState> = _state.asStateFlow()

    private val _effects = MutableSharedFlow<RegistrationEffect>(extraBufferCapacity = 1)
    val effects: SharedFlow<RegistrationEffect> = _effects.asSharedFlow()

    fun onAction(action: RegistrationAction) {
        when (action) {
            is RegistrationAction.NameChanged -> _state.update { reducer.onNameChanged(it, action.value.toNameInput()) }
            is RegistrationAction.SurnameChanged -> _state.update { reducer.onSurnameChanged(it, action.value.toNameInput()) }
            is RegistrationAction.AgeChanged -> _state.update { reducer.onAgeChanged(it, action.value.toAgeInput()) }
            is RegistrationAction.EmailChanged -> _state.update { reducer.onEmailChanged(it, action.value.toEmailInput()) }
            is RegistrationAction.PasswordChanged -> _state.update { reducer.onPasswordChanged(it, action.value.toPasswordInput()) }
            RegistrationAction.SubmitClicked -> handleSubmit()
        }
    }

    private fun handleSubmit() {
        if (!_state.value.canSubmit) return
        _state.update(reducer::onSubmitting)
        val form = _state.value.toFormDomainModel()

        viewModelScope.launch {
            val result = authenticator.register(form)
            _state.update { reducer.onRegistrationResult(it, result) }
            if (result == RegistrationResultDomainModel.Success) _effects.emit(RegistrationEffect.NavigateToLogin)
        }
    }
}
