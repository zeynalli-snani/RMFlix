package com.sanani.rmflix.domain.rule

import com.sanani.rmflix.domain.model.AccountDomainModel
import com.sanani.rmflix.domain.model.AccountFieldDomainModel
import com.sanani.rmflix.domain.model.RegistrationFormDomainModel
import com.sanani.rmflix.domain.model.ValidationErrorDomainModel
import javax.inject.Inject

class AccountValidator @Inject constructor() {

    // same trimming on both forms so stored and typed emails match
    fun normalizeEmail(email: String): String = email.trim()

    fun validateRegistration(form: RegistrationFormDomainModel): Map<AccountFieldDomainModel, ValidationErrorDomainModel> = buildMap {
        if (form.name.isBlank()) put(AccountFieldDomainModel.Name, ValidationErrorDomainModel.NameRequired)
        if (form.surname.isBlank()) put(AccountFieldDomainModel.Surname, ValidationErrorDomainModel.SurnameRequired)
        if (parseAge(form.age) == null) put(AccountFieldDomainModel.Age, ValidationErrorDomainModel.InvalidAge)
        if (!isValidEmail(form.email)) put(AccountFieldDomainModel.Email, ValidationErrorDomainModel.InvalidEmail)
        if (form.password.isBlank() || form.password.length < MIN_PASSWORD_LENGTH) {
            put(AccountFieldDomainModel.Password, ValidationErrorDomainModel.PasswordTooShort)
        }
    }

    fun validateLogin(email: String, password: String): Map<AccountFieldDomainModel, ValidationErrorDomainModel> = buildMap {
        if (!isValidEmail(email)) put(AccountFieldDomainModel.Email, ValidationErrorDomainModel.InvalidEmail)
        if (password.isEmpty()) put(AccountFieldDomainModel.Password, ValidationErrorDomainModel.PasswordRequired)
    }

    // returns null when the form is not valid
    fun toAccount(form: RegistrationFormDomainModel): AccountDomainModel? {
        if (validateRegistration(form).isNotEmpty()) return null
        val age = parseAge(form.age) ?: return null
        return AccountDomainModel(
            name = form.name.trim(),
            surname = form.surname.trim(),
            age = age,
            email = normalizeEmail(form.email),
            password = form.password,
        )
    }

    private fun parseAge(age: String): Int? = age.trim().toIntOrNull()?.takeIf { it > 0 }

    private fun isValidEmail(email: String): Boolean = EMAIL_PATTERN.matches(normalizeEmail(email))

    private companion object {
        const val MIN_PASSWORD_LENGTH = 8
        val EMAIL_PATTERN = Regex("""^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\.[A-Za-z0-9-]+)*\.[A-Za-z]{2,}$""")
    }
}
