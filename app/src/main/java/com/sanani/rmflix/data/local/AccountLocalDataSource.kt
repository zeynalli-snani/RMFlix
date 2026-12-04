package com.sanani.rmflix.data.local

import android.content.Context
import android.content.SharedPreferences
import android.graphics.BitmapFactory
import android.net.Uri
import com.sanani.rmflix.data.model.CredentialsDataModel
import com.sanani.rmflix.data.model.PhotoSaveResultDataModel
import com.sanani.rmflix.data.model.ProfileInfoDataModel
import com.sanani.rmflix.di.IoDispatcher
import com.sanani.rmflix.di.ProfilePreferences
import com.sanani.rmflix.extensions.commitEdits
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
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

    // an account counts only when both halves can be read, leftovers of a broken one are removed
    suspend fun hasAccount(): Boolean = withContext(ioDispatcher) {
        val complete = encryptedAccountStore.readCredentials() != null && readProfileInfoNow() != null
        val hasLeftovers = encryptedAccountStore.hasCredentials() || profilePreferences.contains(KEY_NAME)
        if (!complete && hasLeftovers) clearEverything()
        complete
    }

    // never leaves half an account behind, a new account starts signed out
    suspend fun saveAccount(profile: ProfileInfoDataModel, credentials: CredentialsDataModel): Boolean = withContext(ioDispatcher) {
        val saved = profilePreferences.commitEdits {
            putString(KEY_NAME, profile.name)
            putString(KEY_SURNAME, profile.surname)
            putInt(KEY_AGE, profile.age)
            remove(KEY_PHOTO_FILE)
        } && encryptedAccountStore.saveCredentials(credentials) && encryptedAccountStore.setSessionActive(false)
        if (!saved) clearEverything()
        saved
    }

    suspend fun readCredentials(): CredentialsDataModel? = withContext(ioDispatcher) { encryptedAccountStore.readCredentials() }

    suspend fun isSessionActive(): Boolean = withContext(ioDispatcher) { encryptedAccountStore.isSessionActive() }

    suspend fun setSessionActive(active: Boolean): Boolean = withContext(ioDispatcher) { encryptedAccountStore.setSessionActive(active) }

    suspend fun readProfileInfo(): ProfileInfoDataModel? = withContext(ioDispatcher) { readProfileInfoNow() }

    // a photo whose file disappeared is reported as no photo
    fun photoPathOf(fileName: String): String? = File(photoDirectory, fileName).takeIf { it.exists() }?.absolutePath

    // copies the picked image into app storage, the original stays where it was
    suspend fun replacePhoto(source: Uri): PhotoSaveResultDataModel = withContext(ioDispatcher) {
        // the picker only offers images, but a document provider can still hand over anything
        val mimeType = context.contentResolver.getType(source)
        if (mimeType != null && mimeType !in SUPPORTED_PHOTO_TYPES) return@withContext PhotoSaveResultDataModel.UnsupportedFormat

        val fileName = "$PHOTO_PREFIX${System.currentTimeMillis()}"
        val target = File(photoDirectory.apply { mkdirs() }, fileName)
        val copyFailure = copyWithLimit(source, target)
        val result = when {
            copyFailure != null -> copyFailure
            // a renamed or broken file is caught here because it does not decode as an image
            !target.isDecodableImage() -> PhotoSaveResultDataModel.UnsupportedFormat
            !profilePreferences.commitEdits { putString(KEY_PHOTO_FILE, fileName) } -> PhotoSaveResultDataModel.Failed
            else -> PhotoSaveResultDataModel.Saved(target.absolutePath)
        }
        if (result is PhotoSaveResultDataModel.Saved) deletePhotos(keep = fileName) else target.delete()
        result
    }

    suspend fun clearAccount(): Boolean = withContext(ioDispatcher) { clearEverything() }

    private fun readProfileInfoNow(): ProfileInfoDataModel? {
        val name = profilePreferences.getString(KEY_NAME, null) ?: return null
        val surname = profilePreferences.getString(KEY_SURNAME, null) ?: return null
        val age = profilePreferences.getInt(KEY_AGE, NO_AGE).takeIf { it > 0 } ?: return null
        return ProfileInfoDataModel(name, surname, age, profilePreferences.getString(KEY_PHOTO_FILE, null))
    }

    private fun clearEverything(): Boolean {
        deletePhotos(keep = null)
        return encryptedAccountStore.clear() && profilePreferences.commitEdits { clear() }
    }

    // returns null when the copy worked, otherwise the reason it stopped
    private suspend fun copyWithLimit(source: Uri, target: File): PhotoSaveResultDataModel? = try {
        val input = context.contentResolver.openInputStream(source) ?: return PhotoSaveResultDataModel.Failed
        input.use { stream ->
            target.outputStream().use { output ->
                val buffer = ByteArray(BUFFER_SIZE)
                var copied = 0L
                while (true) {
                    currentCoroutineContext().ensureActive()
                    val read = stream.read(buffer)
                    if (read == -1) break
                    copied += read
                    if (copied > MAX_PHOTO_BYTES) return PhotoSaveResultDataModel.TooLarge
                    output.write(buffer, 0, read)
                }
            }
        }
        null
    } catch (e: IOException) {
        PhotoSaveResultDataModel.Failed
    } catch (e: SecurityException) {
        PhotoSaveResultDataModel.Failed
    }

    // reads only the image header, so even a huge photo is checked without loading it
    private fun File.isDecodableImage(): Boolean {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(absolutePath, options)
        return options.outWidth > 0 && options.outHeight > 0
    }

    private fun deletePhotos(keep: String?) {
        photoDirectory.listFiles()?.filter { it.name != keep }?.forEach { it.delete() }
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
        private const val BUFFER_SIZE = 8 * 1024
        private const val MAX_PHOTO_BYTES = 10L * 1024 * 1024
        private val SUPPORTED_PHOTO_TYPES = setOf("image/jpeg", "image/png", "image/webp", "image/gif", "image/heic", "image/heif")
    }
}
