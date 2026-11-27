package com.sanani.rmflix.presentation.model

import androidx.annotation.StringRes

// a message string plus its optional format argument, like an http code
data class ErrorMessageUiModel(
    @StringRes val messageRes: Int,
    val argument: Int? = null,
)
