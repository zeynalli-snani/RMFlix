package com.sanani.rmflix.presentation.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sanani.rmflix.domain.interactor.Authenticator
import com.sanani.rmflix.presentation.reducer.SessionReducer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// checks the stored session once for the activity that hosts it, also after process recreation
@HiltViewModel
class SessionViewModel @Inject constructor(
    private val authenticator: Authenticator,
    private val reducer: SessionReducer,
) : ViewModel() {

    private val _state = MutableStateFlow(SessionState())
    val state: StateFlow<SessionState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val session = authenticator.getSessionState()
            _state.update { reducer.onSessionChecked(it, session) }
        }
    }
}
