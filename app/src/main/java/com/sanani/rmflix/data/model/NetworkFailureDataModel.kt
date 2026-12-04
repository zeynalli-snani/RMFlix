package com.sanani.rmflix.data.model

sealed interface NetworkFailureDataModel {
    data class Http(val code: Int) : NetworkFailureDataModel
    data object Connection : NetworkFailureDataModel
    data object Tls : NetworkFailureDataModel
    data object Timeout : NetworkFailureDataModel
    data object Decoding : NetworkFailureDataModel
    data object Unknown : NetworkFailureDataModel
}
