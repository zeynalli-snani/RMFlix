package com.sanani.rmflix.presentation.mapper

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.sanani.rmflix.R
import com.sanani.rmflix.exception.CharacterBrowsingException
import com.sanani.rmflix.exception.NetworkException
import com.sanani.rmflix.presentation.model.ErrorMessageUiModel

fun Throwable.toErrorMessage(): ErrorMessageUiModel {
    val networkError = (this as? CharacterBrowsingException)?.cause ?: this as? NetworkException
    return when (networkError) {
        is NetworkException.Connection -> ErrorMessageUiModel(R.string.error_connection)
        is NetworkException.Timeout -> ErrorMessageUiModel(R.string.error_timeout)
        is NetworkException.SecureConnection -> ErrorMessageUiModel(R.string.error_secure_connection)
        is NetworkException.Http -> ErrorMessageUiModel(R.string.error_http, networkError.code)
        is NetworkException.Decoding -> ErrorMessageUiModel(R.string.error_decoding)
        is NetworkException.Unknown, null -> ErrorMessageUiModel(R.string.error_unknown)
    }
}

@Composable
fun ErrorMessageUiModel.asString(): String =
    if (argument == null) stringResource(messageRes) else stringResource(messageRes, argument)
