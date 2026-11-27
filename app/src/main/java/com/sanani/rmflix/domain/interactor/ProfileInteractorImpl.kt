package com.sanani.rmflix.domain.interactor

import com.sanani.rmflix.domain.model.ProfileDomainModel
import com.sanani.rmflix.domain.repository.AccountRepository
import com.sanani.rmflix.exception.AccountStorageException
import com.sanani.rmflix.extensions.runSuspendCatching
import javax.inject.Inject

class ProfileInteractorImpl @Inject constructor(
    private val accountRepository: AccountRepository,
) : ProfileInteractor {

    override suspend fun getProfile(): Result<ProfileDomainModel> = runSuspendCatching {
        accountRepository.getProfile() ?: throw AccountStorageException("no saved account")
    }

    override suspend fun changePhoto(sourceUri: String): Result<String> = runSuspendCatching {
        accountRepository.replaceProfilePhoto(sourceUri)
    }

    // removes the session, the account and our photo copy
    override suspend fun logOut(): Result<Unit> = runSuspendCatching {
        accountRepository.clearAccount()
    }
}
