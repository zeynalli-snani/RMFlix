package com.sanani.rmflix.domain.interactor

import com.sanani.rmflix.domain.model.LoginResultDomainModel
import com.sanani.rmflix.domain.model.RegistrationFormDomainModel
import com.sanani.rmflix.domain.model.RegistrationResultDomainModel
import com.sanani.rmflix.domain.model.SessionStateDomainModel

interface AuthInteractor {
    suspend fun getSessionState(): SessionStateDomainModel
    suspend fun register(form: RegistrationFormDomainModel): RegistrationResultDomainModel
    suspend fun logIn(email: String, password: String): LoginResultDomainModel
}
