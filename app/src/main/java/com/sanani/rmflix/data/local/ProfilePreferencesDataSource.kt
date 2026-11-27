package com.sanani.rmflix.data.local

import android.content.SharedPreferences
import com.sanani.rmflix.data.model.ProfileInfoDataModel
import com.sanani.rmflix.di.IoDispatcher
import com.sanani.rmflix.di.ProfilePreferences
import com.sanani.rmflix.extensions.commitEdits
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class ProfilePreferencesDataSource @Inject constructor(
    @ProfilePreferences private val preferences: SharedPreferences,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) {

    suspend fun read(): ProfileInfoDataModel? = withContext(ioDispatcher) {
        val name = preferences.getString(KEY_NAME, null) ?: return@withContext null
        val surname = preferences.getString(KEY_SURNAME, null) ?: return@withContext null
        val age = preferences.getInt(KEY_AGE, NO_AGE).takeIf { it > 0 } ?: return@withContext null
        ProfileInfoDataModel(name, surname, age, preferences.getString(KEY_PHOTO_FILE, null))
    }

    suspend fun save(profile: ProfileInfoDataModel): Boolean = withContext(ioDispatcher) {
        preferences.commitEdits {
            putString(KEY_NAME, profile.name)
            putString(KEY_SURNAME, profile.surname)
            putInt(KEY_AGE, profile.age)
            remove(KEY_PHOTO_FILE)
        }
    }

    suspend fun savePhotoFileName(fileName: String): Boolean = withContext(ioDispatcher) {
        preferences.commitEdits { putString(KEY_PHOTO_FILE, fileName) }
    }

    suspend fun clear(): Boolean = withContext(ioDispatcher) {
        preferences.commitEdits { clear() }
    }

    private companion object {
        const val KEY_NAME = "name"
        const val KEY_SURNAME = "surname"
        const val KEY_AGE = "age"
        const val KEY_PHOTO_FILE = "photo_file_name"
        const val NO_AGE = -1
    }
}
