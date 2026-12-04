package com.sanani.rmflix.data.local

import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import com.sanani.rmflix.data.model.CredentialsDataModel
import com.sanani.rmflix.di.SecurePreferences
import com.sanani.rmflix.extensions.commitEdits
import java.io.IOException
import java.security.GeneralSecurityException
import java.security.KeyStore
import java.security.ProviderException
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

// email, password and session marker stored as aes gcm ciphertext plus iv, call off the main thread
@Singleton
class EncryptedAccountStore @Inject constructor(
    @SecurePreferences private val preferences: SharedPreferences,
) {

    private val keyStore: KeyStore by lazy {
        KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
    }

    fun hasCredentials(): Boolean = preferences.contains(KEY_EMAIL.ciphertextKey())

    fun saveCredentials(credentials: CredentialsDataModel): Boolean = preferences.commitEdits {
        putEncrypted(KEY_EMAIL, credentials.email)
        putEncrypted(KEY_PASSWORD, credentials.password)
    }

    fun readCredentials(): CredentialsDataModel? {
        val email = readDecrypted(KEY_EMAIL) ?: return null
        val password = readDecrypted(KEY_PASSWORD) ?: return null
        return CredentialsDataModel(email, password)
    }

    fun setSessionActive(active: Boolean): Boolean = preferences.commitEdits {
        if (active) {
            putEncrypted(KEY_SESSION, SESSION_ACTIVE)
        } else {
            remove(KEY_SESSION.ciphertextKey())
            remove(KEY_SESSION.ivKey())
        }
    }

    fun isSessionActive(): Boolean = readDecrypted(KEY_SESSION) == SESSION_ACTIVE

    fun clear(): Boolean = preferences.commitEdits { clear() }

    // the keystore picks a fresh random iv for every encryption
    private fun SharedPreferences.Editor.putEncrypted(key: String, value: String) {
        val cipher = Cipher.getInstance(TRANSFORMATION).apply { init(Cipher.ENCRYPT_MODE, getOrCreateKey()) }
        putString(key.ciphertextKey(), cipher.doFinal(value.toByteArray(Charsets.UTF_8)).toBase64())
        putString(key.ivKey(), cipher.iv.toBase64())
    }

    // a value we cannot decrypt, for example after the key was lost, counts as missing
    private fun readDecrypted(key: String): String? {
        val ciphertext = preferences.getString(key.ciphertextKey(), null) ?: return null
        val iv = preferences.getString(key.ivKey(), null) ?: return null
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(TAG_LENGTH_BITS, iv.fromBase64()))
            String(cipher.doFinal(ciphertext.fromBase64()), Charsets.UTF_8)
        } catch (e: GeneralSecurityException) {
            null
        } catch (e: ProviderException) {
            null
        } catch (e: IOException) {
            null
        } catch (e: IllegalArgumentException) {
            null
        }
    }

    private fun getOrCreateKey(): SecretKey =
        (keyStore.getEntry(KEY_ALIAS, null) as? KeyStore.SecretKeyEntry)?.secretKey ?: createKey()

    private fun createKey(): SecretKey {
        val spec = KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(KEY_SIZE_BITS)
            .setRandomizedEncryptionRequired(true)
            .build()
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
            .apply { init(spec) }
            .generateKey()
    }

    private fun String.ciphertextKey() = "${this}_ciphertext"
    private fun String.ivKey() = "${this}_iv"
    private fun ByteArray.toBase64(): String = Base64.encodeToString(this, Base64.NO_WRAP)
    private fun String.fromBase64(): ByteArray = Base64.decode(this, Base64.NO_WRAP)

    companion object {
        // also listed in the backup exclusion rules
        const val FILE_NAME = "secure_account_prefs"

        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "rmflix_account_key"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val TAG_LENGTH_BITS = 128
        private const val KEY_SIZE_BITS = 256
        private const val KEY_EMAIL = "email"
        private const val KEY_PASSWORD = "password"
        private const val KEY_SESSION = "session"
        private const val SESSION_ACTIVE = "active"
    }
}
