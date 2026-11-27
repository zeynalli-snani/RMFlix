package com.sanani.rmflix.domain.model

enum class AccountFieldDomainModel { Name, Surname, Age, Email, Password }

enum class ValidationErrorDomainModel {
    NameRequired,
    SurnameRequired,
    InvalidAge,
    InvalidEmail,
    PasswordTooShort,
    PasswordRequired,
}
