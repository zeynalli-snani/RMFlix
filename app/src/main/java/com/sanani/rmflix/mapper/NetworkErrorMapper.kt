package com.sanani.rmflix.mapper

import com.sanani.rmflix.data.model.NetworkErrorDataModel
import com.sanani.rmflix.exception.NetworkException

fun NetworkErrorDataModel.toException(): NetworkException = when (this) {
    is NetworkErrorDataModel.Http -> NetworkException.Http(code)
    NetworkErrorDataModel.Connection -> NetworkException.Connection()
    NetworkErrorDataModel.Tls -> NetworkException.SecureConnection()
    NetworkErrorDataModel.Timeout -> NetworkException.Timeout()
    NetworkErrorDataModel.Decoding -> NetworkException.Decoding()
    NetworkErrorDataModel.Unknown -> NetworkException.Unknown()
}
