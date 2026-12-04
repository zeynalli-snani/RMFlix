package com.sanani.rmflix.presentation.mapper

import com.sanani.rmflix.domain.model.RegistrationFormDomainModel
import com.sanani.rmflix.presentation.screen.registration.RegistrationState

// raw text goes to the domain unchanged, trimming and parsing happen there
fun RegistrationState.toFormDomainModel(): RegistrationFormDomainModel = RegistrationFormDomainModel(
    name = name,
    surname = surname,
    age = age,
    email = email,
    password = password,
)
