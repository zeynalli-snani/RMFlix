package com.sanani.rmflix.presentation.mapper

import com.sanani.rmflix.domain.model.RegistrationFormDomainModel
import com.sanani.rmflix.presentation.screen.registration.RegistrationState

const val MAX_NAME_LENGTH = 50
const val MAX_AGE_DIGITS = 3
const val MAX_EMAIL_LENGTH = 254
const val MAX_PASSWORD_LENGTH = 64

// raw text goes to the domain unchanged, trimming and parsing happen there
fun RegistrationState.toFormDomainModel(): RegistrationFormDomainModel = RegistrationFormDomainModel(
    name = name,
    surname = surname,
    age = age,
    email = email,
    password = password,
)

// pasted line breaks are dropped and every field has a length cap
fun String.toNameInput(): String = withoutLineBreaks().take(MAX_NAME_LENGTH)

fun String.toAgeInput(): String = filter { it.isDigit() }.take(MAX_AGE_DIGITS)

fun String.toEmailInput(): String = withoutLineBreaks().take(MAX_EMAIL_LENGTH)

fun String.toPasswordInput(): String = withoutLineBreaks().take(MAX_PASSWORD_LENGTH)

internal fun String.withoutLineBreaks(): String = filterNot { it == '\n' || it == '\r' }
