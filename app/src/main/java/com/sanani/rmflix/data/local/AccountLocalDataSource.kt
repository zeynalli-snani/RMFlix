package com.sanani.rmflix.data.local

import android.content.Context
import android.content.SharedPreferences
import android.net.Uri
import com.sanani.rmflix.data.model.CredentialsDataModel
import com.sanani.rmflix.data.model.ProfileInfoDataModel
import com.sanani.rmflix.di.IoDispatcher
import com.sanani.rmflix.di.ProfilePreferences
import com.sanani.rmflix.extensions.commitEdits
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import javax.inject.Inject

// the whole local account: plain profile prefs, the encrypted store and the private photo copy
class AccountLocalDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
    @ProfilePreferences private val profilePreferences: SharedPreferences,
    private val encryptedAccountStore: EncryptedAccountStore,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {

    private val photoDirectory: File
        get() = File(context.filesDir, PHOTO_DIRECTORY)

    suspend fun hasAccount(): Boolean = withContext(ioDispatcher) { encryptedAccountStore.hasCredentials() }

    // never leaves half an account behind, a new account starts signed out
    suspend fun saveAccount(profile: ProfileInfoDataModel, credentials: CredentialsDataModel): Boolean = withContext(ioDispatcher) {
        val saved = profilePreferences.commitEdits {
            putString(KEY_NAME, profile.name)
            putString(KEY_SURNAME, profile.surname)
            putInt(KEY_AGE, profile.age)
            remove(KEY_PHOTO_FILE)
        } && encryptedAccountStore.saveCredentials(credentials) && encryptedAccountStore.setSessionActive(false)
        if (!saved) {
            profilePreferences.commitEdits { clear() }
            encryptedAccountStore.clear()
        }
        saved
    }

    suspend fun readCredentials(): CredentialsDataModel? = withContext(ioDispatcher) { encryptedAccountStore.readCredentials() }

    suspend fun isSessionActive(): Boolean = withContext(ioDispatcher) { encryptedAccountStore.isSessionActive() }

    suspend fun setSessionActive(active: Boolean): Boolean = withContext(ioDispatcher) { encryptedAccountStore.setSessionActive(active) }

    suspend fun readProfileInfo(): ProfileInfoDataModel? = withContext(ioDispatcher) {
        val name = profilePreferences.getString(KEY_NAME, null) ?: return@withContext null
        val surname = profilePreferences.getString(KEY_SURNAME, null) ?: return@withContext null
        val age = profilePreferences.getInt(KEY_AGE, NO_AGE).takeIf { it > 0 } ?: return@withContext null
        ProfileInfoDataModel(name, surname, age, profilePreferences.getString(KEY_PHOTO_FILE, null))
    }

    fun photoPathOf(fileName: String): String = File(photoDirectory, fileName).absolutePath

    // copies the picked image into app storage, the original stays where it was, returns the new path
    suspend fun replacePhoto(source: Uri): String? = withContext(ioDispatcher) {
        val previous = profilePreferences.getString(KEY_PHOTO_FILE, null)
        val fileName = "$PHOTO_PREFIX${System.currentTimeMillis()}"
        val target = File(photoDirectory.apply { mkdirs() }, fileName)
        val copied = try {
            context.contentResolver.openInputStream(source)?.use { input ->
                target.outputStream().use { input.copyTo(it) }
            } != null
        } catch (e: IOException) {
            false
        } catch (e: SecurityException) {
            false
        }
        if (!copied || !profilePreferences.commitEdits { putString(KEY_PHOTO_FILE, fileName) }) {
            target.delete()
            return@withContext null
        }
        previous?.let { File(photoDirectory, it).delete() }
        target.absolutePath
    }

    suspend fun clearAccount(): Boolean = withContext(ioDispatcher) {
        profilePreferences.getString(KEY_PHOTO_FILE, null)?.let { File(photoDirectory, it).delete() }
        encryptedAccountStore.clear() && profilePreferences.commitEdits { clear() }
    }

    companion object {
        const val PROFILE_FILE_NAME = "profile_prefs"

        private const val PHOTO_DIRECTORY = "profile_photos"
        private const val PHOTO_PREFIX = "profile_"
        private const val KEY_NAME = "name"
        private const val KEY_SURNAME = "surname"
        private const val KEY_AGE = "age"
        private const val KEY_PHOTO_FILE = "photo_file_name"
        private const val NO_AGE = -1
    }
}
