package com.sanani.rmflix.presentation.reducer

import com.sanani.rmflix.presentation.screen.profile.ProfileState
import com.sanani.rmflix.presentation.screen.profile.ProfileUiModel

class ProfileReducer {

    fun onLoading(state: ProfileState): ProfileState = state.copy(isLoading = true)

    fun onProfileLoaded(state: ProfileState, profile: ProfileUiModel): ProfileState =
        state.copy(profile = profile, isLoading = false)

    fun onProfileLoadFailed(state: ProfileState): ProfileState = state.copy(profile = null, isLoading = false)

    fun onPasswordVisibilityToggled(state: ProfileState): ProfileState =
        state.copy(isPasswordVisible = !state.isPasswordVisible)

    // the password is hidden again whenever the user comes back
    fun onPasswordVisibilityReset(state: ProfileState): ProfileState = state.copy(isPasswordVisible = false)

    fun onPhotoSaving(state: ProfileState): ProfileState = state.copy(isSavingPhoto = true)

    fun onPhotoSaved(state: ProfileState, photoPath: String): ProfileState =
        state.copy(isSavingPhoto = false, profile = state.profile?.copy(photoPath = photoPath))

    fun onPhotoSaveFailed(state: ProfileState): ProfileState = state.copy(isSavingPhoto = false)

    fun onLogoutRequested(state: ProfileState): ProfileState = state.copy(isLogoutDialogVisible = true)

    fun onLogoutDismissed(state: ProfileState): ProfileState = state.copy(isLogoutDialogVisible = false)

    fun onLoggingOut(state: ProfileState): ProfileState = state.copy(isLogoutDialogVisible = false, isLoggingOut = true)

    fun onLogoutFailed(state: ProfileState): ProfileState = state.copy(isLoggingOut = false)
}
