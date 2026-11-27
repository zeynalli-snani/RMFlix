package com.sanani.rmflix.data.model

// the non secret part of the account kept in plain preferences
data class ProfileInfoDataModel(
    val name: String,
    val surname: String,
    val age: Int,
    val photoFileName: String?,
)
