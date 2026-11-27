package com.sanani.rmflix.domain.model

sealed interface RegistrationResultDomainModel {
    data object Success : RegistrationResultDomainModel
    data class Invalid(val errors: Map<AccountFieldDomainModel, ValidationErrorDomainModel>) : RegistrationResultDomainModel
    data object AccountAlreadyExists : RegistrationResultDomainModel
    data object SaveFailed : RegistrationResultDomainModel
}

sealed interface LoginResultDomainModel {
    data object Success : LoginResultDomainModel
    data class Invalid(val errors: Map<AccountFieldDomainModel, ValidationErrorDomainModel>) : LoginResultDomainModel
    data object WrongCredentials : LoginResultDomainModel
    data object Failed : LoginResultDomainModel
}
