package com.sanani.rmflix.domain.model

// raw registration input exactly as the user typed it
data class RegistrationFormDomainModel(
    val name: String,
    val surname: String,
    val age: String,
    val email: String,
    val password: String,
)
