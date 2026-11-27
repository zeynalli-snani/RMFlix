package com.sanani.rmflix.domain.rule

import com.sanani.rmflix.domain.model.CredentialsDomainModel
import javax.inject.Inject

class CredentialsMatcher @Inject constructor() {

    // email comes in already trimmed, password is compared exactly as typed
    fun matches(stored: CredentialsDomainModel, supplied: CredentialsDomainModel): Boolean =
        stored.email == supplied.email && stored.password == supplied.password
}
