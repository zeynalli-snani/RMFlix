package com.sanani.rmflix.presentation.main.profile

import androidx.annotation.StringRes
import com.sanani.rmflix.presentation.model.ProfileUiModel

data class ProfileState(
    val profile: ProfileUiModel? = null,
    val isLoading: Boolean = true,
    val isPasswordVisible: Boolean = false,
    val isLogoutDialogVisible: Boolean = false,
    val isSavingPhoto: Boolean = false,
    val isLoggingOut: Boolean = false,
) {
    val hasPhoto: Boolean get() = profile?.photoPath != null
}

sealed interface ProfileAction {
    data object ChangePhotoClicked : ProfileAction

    // null when the user closed the picker without choosing
    data class PhotoPicked(val uri: String?) : ProfileAction
    data object PasswordVisibilityToggled : ProfileAction
    data object ScreenLeft : ProfileAction
    data object LogOutClicked : ProfileAction
    data object LogOutDismissed : ProfileAction
    data object LogOutConfirmed : ProfileAction
    data object RetryClicked : ProfileAction
}

sealed interface ProfileEffect {
    data object LaunchPhotoPicker : ProfileEffect
    data class ShowMessage(@StringRes val messageRes: Int) : ProfileEffect
    data object NavigateToRegistration : ProfileEffect
}
