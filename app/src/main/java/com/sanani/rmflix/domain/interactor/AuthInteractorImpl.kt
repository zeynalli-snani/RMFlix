package com.sanani.rmflix.domain.interactor

import com.sanani.rmflix.domain.model.CredentialsDomainModel
import com.sanani.rmflix.domain.model.LoginResultDomainModel
import com.sanani.rmflix.domain.model.RegistrationFormDomainModel
import com.sanani.rmflix.domain.model.RegistrationResultDomainModel
import com.sanani.rmflix.domain.model.SessionStateDomainModel
import com.sanani.rmflix.domain.repository.AccountRepository
import com.sanani.rmflix.domain.rule.AccountValidator
import com.sanani.rmflix.domain.rule.CredentialsMatcher
import com.sanani.rmflix.extensions.runSuspendCatching
import javax.inject.Inject

class AuthInteractorImpl @Inject constructor(
    private val accountRepository: AccountRepository,
    private val accountValidator: AccountValidator,
    private val credentialsMatcher: CredentialsMatcher,
) : AuthInteractor {

    override suspend fun getSessionState(): SessionStateDomainModel = when {
        !accountRepository.hasAccount() -> SessionStateDomainModel.NoAccount
        accountRepository.isSessionActive() -> SessionStateDomainModel.SignedIn
        else -> SessionStateDomainModel.SignedOut
    }

    override suspend fun register(form: RegistrationFormDomainModel): RegistrationResultDomainModel {
        if (accountRepository.hasAccount()) return RegistrationResultDomainModel.AccountAlreadyExists

        val errors = accountValidator.validateRegistration(form)
        val account = accountValidator.toAccount(form)
        if (errors.isNotEmpty() || account == null) return RegistrationResultDomainModel.Invalid(errors)

        // a new account always starts signed out
        return runSuspendCatching {
            accountRepository.saveAccount(account)
            accountRepository.setSessionActive(false)
        }.fold(
            onSuccess = { RegistrationResultDomainModel.Success },
            onFailure = { RegistrationResultDomainModel.SaveFailed },
        )
    }

    override suspend fun logIn(email: String, password: String): LoginResultDomainModel {
        val errors = accountValidator.validateLogin(email, password)
        if (errors.isNotEmpty()) return LoginResultDomainModel.Invalid(errors)

        val supplied = CredentialsDomainModel(accountValidator.normalizeEmail(email), password)
        return runSuspendCatching {
            val stored = accountRepository.getCredentials()
            if (stored == null || !credentialsMatcher.matches(stored, supplied)) {
                LoginResultDomainModel.WrongCredentials
            } else {
                accountRepository.setSessionActive(true)
                LoginResultDomainModel.Success
            }
        }.getOrElse { LoginResultDomainModel.Failed }
    }
}
