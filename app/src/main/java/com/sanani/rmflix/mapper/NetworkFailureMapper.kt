package com.sanani.rmflix.mapper

import com.sanani.rmflix.data.model.NetworkFailureDataModel
import com.sanani.rmflix.exception.NetworkException

fun NetworkFailureDataModel.toException(): NetworkException = when (this) {
    is NetworkFailureDataModel.Http -> NetworkException.Http(code)
    NetworkFailureDataModel.Connection -> NetworkException.Connection()
    NetworkFailureDataModel.Tls -> NetworkException.SecureConnection()
    NetworkFailureDataModel.Timeout -> NetworkException.Timeout()
    NetworkFailureDataModel.Decoding -> NetworkException.Decoding()
    NetworkFailureDataModel.Unknown -> NetworkException.Unknown()
}
