package com.sanani.rmflix.presentation.screen.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sanani.rmflix.R
import com.sanani.rmflix.domain.interactor.ProfileInteractor
import com.sanani.rmflix.presentation.mapper.toPhotoErrorRes
import com.sanani.rmflix.presentation.mapper.toUiModel
import com.sanani.rmflix.presentation.reducer.ProfileReducer
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val profileInteractor: ProfileInteractor,
    private val reducer: ProfileReducer,
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    private val _effects = MutableSharedFlow<ProfileEffect>(extraBufferCapacity = 1)
    val effects: SharedFlow<ProfileEffect> = _effects.asSharedFlow()

    init {
        loadProfile()
    }

    fun onAction(action: ProfileAction) {
        when (action) {
            ProfileAction.ChangePhotoClicked -> handleChangePhoto()
            is ProfileAction.PhotoPicked -> handlePhotoPicked(action.uri)
            ProfileAction.PhotoPickerUnavailable -> _effects.tryEmit(ProfileEffect.ShowMessage(R.string.error_photo_picker_unavailable))
            ProfileAction.PasswordVisibilityToggled -> _state.update(reducer::onPasswordVisibilityToggled)
            ProfileAction.ScreenLeft -> _state.update(reducer::onPasswordVisibilityReset)
            ProfileAction.LogOutClicked -> _state.update(reducer::onLogoutRequested)
            ProfileAction.LogOutDismissed -> _state.update(reducer::onLogoutDismissed)
            ProfileAction.LogOutConfirmed -> handleLogOut()
            ProfileAction.RetryClicked -> loadProfile()
        }
    }

    private fun loadProfile() {
        _state.update(reducer::onLoading)
        viewModelScope.launch {
            profileInteractor.getProfile()
                .onSuccess { profile -> _state.update { reducer.onProfileLoaded(it, profile.toUiModel()) } }
                .onFailure { _state.update(reducer::onProfileLoadFailed) }
        }
    }

    private fun handleChangePhoto() {
        if (_state.value.isSavingPhoto) return
        _effects.tryEmit(ProfileEffect.LaunchPhotoPicker)
    }

    // a cancelled picker keeps the current photo
    private fun handlePhotoPicked(uri: String?) {
        if (uri == null) return
        _state.update(reducer::onPhotoSaving)
        viewModelScope.launch {
            profileInteractor.changePhoto(uri)
                .onSuccess { path -> _state.update { reducer.onPhotoSaved(it, path) } }
                .onFailure { error ->
                    _state.update(reducer::onPhotoSaveFailed)
                    _effects.emit(ProfileEffect.ShowMessage(error.toPhotoErrorRes()))
                }
        }
    }

    private fun handleLogOut() {
        if (_state.value.isLoggingOut) return
        _state.update(reducer::onLoggingOut)
        viewModelScope.launch {
            profileInteractor.logOut()
                .onSuccess { _effects.emit(ProfileEffect.NavigateToRegistration) }
                .onFailure {
                    _state.update(reducer::onLogoutFailed)
                    _effects.emit(ProfileEffect.ShowMessage(R.string.error_logout_failed))
                }
        }
    }
}
