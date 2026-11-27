package com.sanani.rmflix.data.repository

import androidx.core.net.toUri
import com.sanani.rmflix.data.local.ProfilePhotoDataSource
import com.sanani.rmflix.data.local.ProfilePreferencesDataSource
import com.sanani.rmflix.data.local.SecureAccountDataSource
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
    private val profilePreferences: ProfilePreferencesDataSource,
    private val secureAccount: SecureAccountDataSource,
    private val profilePhotos: ProfilePhotoDataSource,
) : AccountRepository {

    override suspend fun hasAccount(): Boolean = secureAccount.hasCredentials()

    override suspend fun saveAccount(account: AccountDomainModel) {
        val saved = profilePreferences.save(account.toProfileInfoDataModel()) &&
            secureAccount.saveCredentials(account.toCredentialsDataModel())
        if (!saved) {
            // never leave half an account behind
            profilePreferences.clear()
            secureAccount.clear()
            throw AccountStorageException("account could not be saved")
        }
    }

    override suspend fun getCredentials(): CredentialsDomainModel? = secureAccount.readCredentials()?.toDomainModel()

    override suspend fun isSessionActive(): Boolean = secureAccount.isSessionActive()

    override suspend fun setSessionActive(active: Boolean) {
        if (!secureAccount.setSessionActive(active)) throw AccountStorageException("session could not be saved")
    }

    override suspend fun getProfile(): ProfileDomainModel? {
        val info = profilePreferences.read() ?: return null
        val credentials = secureAccount.readCredentials() ?: return null
        return info.toDomainModel(credentials, info.photoFileName?.let(profilePhotos::pathOf))
    }

    override suspend fun replaceProfilePhoto(sourceUri: String): String {
        val previous = profilePreferences.read()?.photoFileName
        val fileName = profilePhotos.copyToPrivateStorage(sourceUri.toUri())
            ?: throw AccountStorageException("photo could not be copied")
        if (!profilePreferences.savePhotoFileName(fileName)) {
            profilePhotos.delete(fileName)
            throw AccountStorageException("photo could not be saved")
        }
        previous?.let { profilePhotos.delete(it) }
        return profilePhotos.pathOf(fileName)
    }

    override suspend fun clearAccount() {
        val photoFileName = profilePreferences.read()?.photoFileName
        val cleared = secureAccount.clear() && profilePreferences.clear()
        photoFileName?.let { profilePhotos.delete(it) }
        if (!cleared) throw AccountStorageException("account could not be removed")
    }
}
