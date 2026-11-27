package com.sanani.rmflix.domain.model

data class ProfileDomainModel(
    val name: String,
    val surname: String,
    val age: Int,
    val email: String,
    val password: String,
    val photoPath: String?,
)
