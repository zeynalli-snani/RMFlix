package com.sanani.rmflix.data.model

sealed interface NetworkResultDataModel<out T> {
    data class Success<T>(val data: T) : NetworkResultDataModel<T>
    data class Failure(val error: NetworkErrorDataModel) : NetworkResultDataModel<Nothing>
}

sealed interface NetworkErrorDataModel {
    data class Http(val code: Int) : NetworkErrorDataModel
    data object Connection : NetworkErrorDataModel
    data object Tls : NetworkErrorDataModel
    data object Timeout : NetworkErrorDataModel
    data object Decoding : NetworkErrorDataModel
    data object Unknown : NetworkErrorDataModel
}
