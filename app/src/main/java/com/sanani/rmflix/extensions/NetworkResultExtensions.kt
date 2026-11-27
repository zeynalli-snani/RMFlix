package com.sanani.rmflix.extensions

import com.sanani.rmflix.data.model.NetworkResultDataModel

inline fun <T, R> NetworkResultDataModel<T>.map(transform: (T) -> R): NetworkResultDataModel<R> = when (this) {
    is NetworkResultDataModel.Success -> NetworkResultDataModel.Success(transform(data))
    is NetworkResultDataModel.Failure -> this
}
