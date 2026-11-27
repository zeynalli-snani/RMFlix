package com.sanani.rmflix.domain.repository

import com.sanani.rmflix.domain.model.AccountDomainModel
import com.sanani.rmflix.domain.model.CredentialsDomainModel
import com.sanani.rmflix.domain.model.ProfileDomainModel

// write methods throw AccountStorageException when saving fails
interface AccountRepository {
    suspend fun hasAccount(): Boolean
    suspend fun saveAccount(account: AccountDomainModel)
    suspend fun getCredentials(): CredentialsDomainModel?
    suspend fun isSessionActive(): Boolean
    suspend fun setSessionActive(active: Boolean)
    suspend fun getProfile(): ProfileDomainModel?

    // returns the path of the new private copy
    suspend fun replaceProfilePhoto(sourceUri: String): String
    suspend fun clearAccount()
}
