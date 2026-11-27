package com.sanani.rmflix.data.local

import android.content.Context
import android.net.Uri
import com.sanani.rmflix.di.IoDispatcher
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import javax.inject.Inject

class ProfilePhotoDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {

    private val photoDirectory: File
        get() = File(context.filesDir, PHOTO_DIRECTORY)

    // copies the picked image into app storage, the original stays where it was
    suspend fun copyToPrivateStorage(source: Uri): String? = withContext(ioDispatcher) {
        val fileName = "$FILE_PREFIX${System.currentTimeMillis()}"
        val target = File(photoDirectory.apply { mkdirs() }, fileName)
        try {
            val input = context.contentResolver.openInputStream(source) ?: return@withContext null
            input.use { stream -> target.outputStream().use { stream.copyTo(it) } }
            fileName
        } catch (e: IOException) {
            target.delete()
            null
        } catch (e: SecurityException) {
            target.delete()
            null
        }
    }

    fun pathOf(fileName: String): String = File(photoDirectory, fileName).absolutePath

    suspend fun delete(fileName: String): Boolean = withContext(ioDispatcher) {
        val file = File(photoDirectory, fileName)
        !file.exists() || file.delete()
    }

    private companion object {
        const val PHOTO_DIRECTORY = "profile_photos"
        const val FILE_PREFIX = "profile_"
    }
}
