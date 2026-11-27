package com.sanani.rmflix.presentation.session

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sanani.rmflix.domain.interactor.AuthInteractor
import com.sanani.rmflix.domain.model.SessionStateDomainModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

// activity level check of the stored session, null while it is still being read
@HiltViewModel
class SessionGateViewModel @Inject constructor(
    authInteractor: AuthInteractor,
) : ViewModel() {

    val sessionState: StateFlow<SessionStateDomainModel?> =
        flow { emit(authInteractor.getSessionState()) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)
}
