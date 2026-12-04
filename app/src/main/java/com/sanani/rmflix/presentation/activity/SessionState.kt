package com.sanani.rmflix.presentation.activity

import com.sanani.rmflix.domain.model.SessionStateDomainModel

// nothing is shown while the stored session is still being checked
data class SessionState(
    val isChecking: Boolean = true,
    val session: SessionStateDomainModel = SessionStateDomainModel.NoAccount,
)
