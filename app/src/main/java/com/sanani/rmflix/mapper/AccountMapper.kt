package com.sanani.rmflix.mapper

import com.sanani.rmflix.data.model.CredentialsDataModel
import com.sanani.rmflix.data.model.ProfileInfoDataModel
import com.sanani.rmflix.domain.model.AccountDomainModel
import com.sanani.rmflix.domain.model.CredentialsDomainModel
import com.sanani.rmflix.domain.model.ProfileDomainModel

fun AccountDomainModel.toProfileInfoDataModel(): ProfileInfoDataModel =
    ProfileInfoDataModel(name = name, surname = surname, age = age, photoFileName = null)

fun AccountDomainModel.toCredentialsDataModel(): CredentialsDataModel =
    CredentialsDataModel(email = email, password = password)

fun CredentialsDataModel.toDomainModel(): CredentialsDomainModel =
    CredentialsDomainModel(email = email, password = password)

fun ProfileInfoDataModel.toDomainModel(credentials: CredentialsDataModel, photoPath: String?): ProfileDomainModel =
    ProfileDomainModel(
        name = name,
        surname = surname,
        age = age,
        email = credentials.email,
        password = credentials.password,
        photoPath = photoPath,
    )
