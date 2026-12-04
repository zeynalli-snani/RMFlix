package com.sanani.rmflix.data.model

sealed interface PhotoSaveResultDataModel {
    data class Saved(val path: String) : PhotoSaveResultDataModel
    data object UnsupportedFormat : PhotoSaveResultDataModel
    data object TooLarge : PhotoSaveResultDataModel
    data object Failed : PhotoSaveResultDataModel
}
