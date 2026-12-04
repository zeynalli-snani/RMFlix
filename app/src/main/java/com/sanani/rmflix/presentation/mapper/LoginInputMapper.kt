package com.sanani.rmflix.presentation.mapper

import com.sanani.rmflix.domain.model.CredentialsDomainModel
import com.sanani.rmflix.presentation.screen.login.LoginState

// raw text goes to the domain unchanged, trimming happens there
fun LoginState.toCredentialsDomainModel(): CredentialsDomainModel =
    CredentialsDomainModel(email = email, password = password)
