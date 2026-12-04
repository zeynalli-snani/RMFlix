package com.sanani.rmflix.domain.interactor

import com.sanani.rmflix.domain.model.AccountDomainModel
import com.sanani.rmflix.domain.model.AccountFieldDomainModel
import com.sanani.rmflix.domain.model.CredentialsDomainModel
import com.sanani.rmflix.domain.model.LoginResultDomainModel
import com.sanani.rmflix.domain.model.RegistrationFormDomainModel
import com.sanani.rmflix.domain.model.RegistrationResultDomainModel
import com.sanani.rmflix.domain.model.SessionStateDomainModel
import com.sanani.rmflix.domain.model.ValidationErrorDomainModel
import com.sanani.rmflix.domain.repository.AccountRepository
import com.sanani.rmflix.extensions.runSuspendCatching
import javax.inject.Inject

class AuthenticatorImpl @Inject constructor(
    private val accountRepository: AccountRepository,
) : Authenticator {

    // unreadable storage is treated as no account so the app never crashes at launch
    override suspend fun getSessionState(): SessionStateDomainModel = runSuspendCatching {
        when {
            !accountRepository.hasAccount() -> SessionStateDomainModel.NoAccount
            accountRepository.isSessionActive() -> SessionStateDomainModel.SignedIn
            else -> SessionStateDomainModel.SignedOut
        }
    }.getOrDefault(SessionStateDomainModel.NoAccount)

    override suspend fun register(form: RegistrationFormDomainModel): RegistrationResultDomainModel {
        if (accountRepository.hasAccount()) return RegistrationResultDomainModel.AccountAlreadyExists

        val errors = validateRegistration(form)
        val age = parseAge(form.age)
        if (errors.isNotEmpty() || age == null) return RegistrationResultDomainModel.Invalid(errors)

        val account = AccountDomainModel(
            name = form.name.trim(),
            surname = form.surname.trim(),
            age = age,
            email = form.email.trim(),
            password = form.password,
        )
        // a new account is saved with an inactive session
        return runSuspendCatching { accountRepository.saveAccount(account) }.fold(
            onSuccess = { RegistrationResultDomainModel.Success },
            onFailure = { RegistrationResultDomainModel.SaveFailed },
        )
    }

    override suspend fun logIn(credentials: CredentialsDomainModel): LoginResultDomainModel {
        val errors = validateLogin(credentials)
        if (errors.isNotEmpty()) return LoginResultDomainModel.Invalid(errors)

        // email is trimmed the same way as on registration, password is kept as typed
        val supplied = credentials.copy(email = credentials.email.trim())
        return runSuspendCatching {
            if (accountRepository.getCredentials()?.matches(supplied) == true) {
                accountRepository.setSessionActive(true)
                LoginResultDomainModel.Success
            } else {
                LoginResultDomainModel.WrongCredentials
            }
        }.getOrElse { LoginResultDomainModel.Failed }
    }

    private fun validateRegistration(form: RegistrationFormDomainModel): Map<AccountFieldDomainModel, ValidationErrorDomainModel> = buildMap {
        if (form.name.isBlank()) put(AccountFieldDomainModel.Name, ValidationErrorDomainModel.NameRequired)
        if (form.surname.isBlank()) put(AccountFieldDomainModel.Surname, ValidationErrorDomainModel.SurnameRequired)
        if (parseAge(form.age) == null) put(AccountFieldDomainModel.Age, ValidationErrorDomainModel.InvalidAge)
        if (!isValidEmail(form.email)) put(AccountFieldDomainModel.Email, ValidationErrorDomainModel.InvalidEmail)
        if (form.password.isBlank() || form.password.length < MIN_PASSWORD_LENGTH) {
            put(AccountFieldDomainModel.Password, ValidationErrorDomainModel.PasswordTooShort)
        }
    }

    private fun validateLogin(credentials: CredentialsDomainModel): Map<AccountFieldDomainModel, ValidationErrorDomainModel> = buildMap {
        if (!isValidEmail(credentials.email)) put(AccountFieldDomainModel.Email, ValidationErrorDomainModel.InvalidEmail)
        if (credentials.password.isEmpty()) put(AccountFieldDomainModel.Password, ValidationErrorDomainModel.PasswordRequired)
    }

    // email addresses are not case sensitive in practice, the password must match exactly
    private fun CredentialsDomainModel.matches(supplied: CredentialsDomainModel): Boolean =
        email.equals(supplied.email, ignoreCase = true) && password == supplied.password

    private fun parseAge(age: String): Int? = age.trim().toIntOrNull()?.takeIf { it in 1..MAX_AGE }

    private fun isValidEmail(email: String): Boolean = EMAIL_PATTERN.matches(email.trim())

    private companion object {
        const val MIN_PASSWORD_LENGTH = 8
        const val MAX_AGE = 150
        val EMAIL_PATTERN = Regex("""^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\.[A-Za-z0-9-]+)*\.[A-Za-z]{2,}$""")
    }
}
