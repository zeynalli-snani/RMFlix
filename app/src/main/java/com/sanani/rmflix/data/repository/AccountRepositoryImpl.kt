package com.sanani.rmflix.data.repository

import androidx.core.net.toUri
import com.sanani.rmflix.data.local.AccountLocalDataSource
import com.sanani.rmflix.data.model.PhotoSaveResultDataModel
import com.sanani.rmflix.exception.ProfilePhotoException
import com.sanani.rmflix.domain.model.AccountDomainModel
import com.sanani.rmflix.domain.model.CredentialsDomainModel
import com.sanani.rmflix.domain.model.ProfileDomainModel
import com.sanani.rmflix.domain.repository.AccountRepository
import com.sanani.rmflix.exception.AccountStorageException
import com.sanani.rmflix.mapper.toCredentialsDataModel
import com.sanani.rmflix.mapper.toDomainModel
import com.sanani.rmflix.mapper.toProfileInfoDataModel
import javax.inject.Inject

class AccountRepositoryImpl @Inject constructor(
    private val localDataSource: AccountLocalDataSource,
) : AccountRepository {

    override suspend fun hasAccount(): Boolean = localDataSource.hasAccount()

    override suspend fun saveAccount(account: AccountDomainModel) {
        if (!localDataSource.saveAccount(account.toProfileInfoDataModel(), account.toCredentialsDataModel())) {
            throw AccountStorageException("account could not be saved")
        }
    }

    override suspend fun getCredentials(): CredentialsDomainModel? = localDataSource.readCredentials()?.toDomainModel()

    override suspend fun isSessionActive(): Boolean = localDataSource.isSessionActive()

    override suspend fun setSessionActive(active: Boolean) {
        if (!localDataSource.setSessionActive(active)) throw AccountStorageException("session could not be saved")
    }

    override suspend fun getProfile(): ProfileDomainModel? {
        val info = localDataSource.readProfileInfo() ?: return null
        val credentials = localDataSource.readCredentials() ?: return null
        return info.toDomainModel(credentials, info.photoFileName?.let(localDataSource::photoPathOf))
    }

    override suspend fun replaceProfilePhoto(sourceUri: String): String =
        when (val result = localDataSource.replacePhoto(sourceUri.toUri())) {
            is PhotoSaveResultDataModel.Saved -> result.path
            PhotoSaveResultDataModel.UnsupportedFormat -> throw ProfilePhotoException.UnsupportedFormat()
            PhotoSaveResultDataModel.TooLarge -> throw ProfilePhotoException.TooLarge()
            PhotoSaveResultDataModel.Failed -> throw ProfilePhotoException.SaveFailed()
        }

    override suspend fun clearAccount() {
        if (!localDataSource.clearAccount()) throw AccountStorageException("account could not be removed")
    }
}
