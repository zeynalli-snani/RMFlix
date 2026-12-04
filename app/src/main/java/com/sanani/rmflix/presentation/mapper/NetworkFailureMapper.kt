package com.sanani.rmflix.presentation.mapper

import androidx.annotation.StringRes
import com.sanani.rmflix.R
import com.sanani.rmflix.exception.CharacterBrowsingException
import com.sanani.rmflix.exception.NetworkException

@StringRes
fun Throwable.toMessageRes(): Int = when ((this as? CharacterBrowsingException)?.cause ?: this) {
    is NetworkException.Connection -> R.string.error_connection
    is NetworkException.Timeout -> R.string.error_timeout
    is NetworkException.SecureConnection -> R.string.error_secure_connection
    is NetworkException.Http -> R.string.error_http
    is NetworkException.Decoding -> R.string.error_decoding
    else -> R.string.error_unknown
}
