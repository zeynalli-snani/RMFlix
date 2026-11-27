package com.sanani.rmflix.domain.interactor

import com.sanani.rmflix.domain.model.ProfileDomainModel

interface ProfileInteractor {
    suspend fun getProfile(): Result<ProfileDomainModel>

    // returns the path of the saved photo
    suspend fun changePhoto(sourceUri: String): Result<String>
    suspend fun logOut(): Result<Unit>
}
