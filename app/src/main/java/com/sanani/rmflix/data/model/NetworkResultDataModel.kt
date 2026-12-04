package com.sanani.rmflix.data.model

sealed interface NetworkResultDataModel<out T> {
    data class Success<T>(val data: T) : NetworkResultDataModel<T>
    data class Failure(val failure: NetworkFailureDataModel) : NetworkResultDataModel<Nothing>
}
