package com.sanani.rmflix.exception

// why a picked photo could not become the profile picture
sealed class ProfilePhotoException(message: String) : Exception(message) {
    class UnsupportedFormat : ProfilePhotoException("photo format is not supported")
    class TooLarge : ProfilePhotoException("photo is too large")
    class SaveFailed : ProfilePhotoException("photo could not be saved")
}
