package com.sanani.rmflix.data.local

import android.content.SharedPreferences
import android.util.Base64
import com.sanani.rmflix.data.model.CredentialsDataModel
import com.sanani.rmflix.data.model.EncryptedValueDataModel
import com.sanani.rmflix.di.IoDispatcher
import com.sanani.rmflix.di.SecurePreferences
import com.sanani.rmflix.extensions.commitEdits
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.security.GeneralSecurityException
import javax.inject.Inject

class SecureAccountDataSource @Inject constructor(
    @SecurePreferences private val preferences: SharedPreferences,
    private val cipher: KeystoreCipher,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {

    suspend fun hasCredentials(): Boolean = withContext(ioDispatcher) {
        preferences.contains(KEY_EMAIL.ciphertextKey())
    }

    suspend fun saveCredentials(credentials: CredentialsDataModel): Boolean = withContext(ioDispatcher) {
        preferences.commitEdits {
            putEncrypted(KEY_EMAIL, credentials.email)
            putEncrypted(KEY_PASSWORD, credentials.password)
        }
    }

    suspend fun readCredentials(): CredentialsDataModel? = withContext(ioDispatcher) {
        val email = readDecrypted(KEY_EMAIL) ?: return@withContext null
        val password = readDecrypted(KEY_PASSWORD) ?: return@withContext null
        CredentialsDataModel(email, password)
    }

    suspend fun setSessionActive(active: Boolean): Boolean = withContext(ioDispatcher) {
        preferences.commitEdits {
            if (active) putEncrypted(KEY_SESSION, SESSION_ACTIVE) else removeEncrypted(KEY_SESSION)
        }
    }

    suspend fun isSessionActive(): Boolean = withContext(ioDispatcher) {
        readDecrypted(KEY_SESSION) == SESSION_ACTIVE
    }

    suspend fun clear(): Boolean = withContext(ioDispatcher) {
        preferences.commitEdits { clear() }
    }

    private fun SharedPreferences.Editor.putEncrypted(key: String, value: String) {
        val encrypted = cipher.encrypt(value)
        putString(key.ciphertextKey(), encrypted.ciphertext.toBase64())
        putString(key.ivKey(), encrypted.iv.toBase64())
    }

    private fun SharedPreferences.Editor.removeEncrypted(key: String) {
        remove(key.ciphertextKey())
        remove(key.ivKey())
    }

    // a value we cannot decrypt, for example after the key was lost, counts as missing
    private fun readDecrypted(key: String): String? {
        val ciphertext = preferences.getString(key.ciphertextKey(), null) ?: return null
        val iv = preferences.getString(key.ivKey(), null) ?: return null
        return try {
            cipher.decrypt(EncryptedValueDataModel(ciphertext.fromBase64(), iv.fromBase64()))
        } catch (e: GeneralSecurityException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    private fun String.ciphertextKey() = "${this}_ciphertext"
    private fun String.ivKey() = "${this}_iv"
    private fun ByteArray.toBase64(): String = Base64.encodeToString(this, Base64.NO_WRAP)
    private fun String.fromBase64(): ByteArray = Base64.decode(this, Base64.NO_WRAP)

    private companion object {
        const val KEY_EMAIL = "email"
        const val KEY_PASSWORD = "password"
        const val KEY_SESSION = "session"
        const val SESSION_ACTIVE = "active"
    }
}
