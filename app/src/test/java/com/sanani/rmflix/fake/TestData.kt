package com.sanani.rmflix.fake

import com.sanani.rmflix.domain.model.CharacterDomainModel
import com.sanani.rmflix.domain.model.CharacterStatusDomainModel
import com.sanani.rmflix.domain.model.RegistrationFormDomainModel

object TestData {

    val validForm = RegistrationFormDomainModel(
        name = "Sanani",
        surname = "Zeynalli",
        age = "22",
        email = "sanani@test.com",
        password = "pass1234",
    )

    fun character(id: Int, status: CharacterStatusDomainModel = CharacterStatusDomainModel.Alive) = CharacterDomainModel(
        id = id,
        name = "Character $id",
        status = status,
        species = "Human",
        gender = "Male",
        origin = null,
        location = null,
        imageUrl = null,
    )
}
