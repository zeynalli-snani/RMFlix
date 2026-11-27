package com.sanani.rmflix.data.model.response

import com.google.gson.annotations.SerializedName

data class CharacterListResponse(
    @SerializedName("info") val info: InfoResponse?,
    @SerializedName("results") val results: List<CharacterResponse>?,
) {
    companion object {
        // used when the api answers 404 for a search with no matches
        fun empty() = CharacterListResponse(info = null, results = emptyList())
    }
}
