package com.sanani.rmflix.presentation.reducer

import com.sanani.rmflix.domain.model.SessionStateDomainModel
import com.sanani.rmflix.presentation.activity.SessionState

class SessionReducer {

    fun onSessionChecked(state: SessionState, session: SessionStateDomainModel): SessionState =
        state.copy(isChecking = false, session = session)
}
