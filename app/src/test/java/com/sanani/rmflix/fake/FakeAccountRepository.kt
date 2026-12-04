package com.sanani.rmflix.fake

import com.sanani.rmflix.domain.model.AccountDomainModel
import com.sanani.rmflix.domain.model.CredentialsDomainModel
import com.sanani.rmflix.domain.model.ProfileDomainModel
import com.sanani.rmflix.domain.repository.AccountRepository
import com.sanani.rmflix.exception.AccountStorageException

// in memory account storage for interactor tests
class FakeAccountRepository : AccountRepository {

    var account: AccountDomainModel? = null
    var sessionActive = false
    var photoPath: String? = null
    var failWrites = false
    var failReads = false

    override suspend fun hasAccount(): Boolean {
        if (failReads) throw AccountStorageException("read failed")
        return account != null
    }

    override suspend fun saveAccount(account: AccountDomainModel) {
        if (failWrites) throw AccountStorageException("write failed")
        this.account = account
    }

    override suspend fun getCredentials(): CredentialsDomainModel? =
        account?.let { CredentialsDomainModel(it.email, it.password) }

    override suspend fun isSessionActive(): Boolean = sessionActive

    override suspend fun setSessionActive(active: Boolean) {
        if (failWrites) throw AccountStorageException("write failed")
        sessionActive = active
    }

    override suspend fun getProfile(): ProfileDomainModel? = account?.let {
        ProfileDomainModel(it.name, it.surname, it.age, it.email, it.password, photoPath)
    }

    override suspend fun replaceProfilePhoto(sourceUri: String): String {
        if (failWrites) throw AccountStorageException("write failed")
        return "/files/profile_photos/copy".also { photoPath = it }
    }

    override suspend fun clearAccount() {
        account = null
        sessionActive = false
        photoPath = null
    }
}
