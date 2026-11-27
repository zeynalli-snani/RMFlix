package com.sanani.rmflix.data.remote

import com.sanani.rmflix.data.model.CharacterPageDataModel
import com.sanani.rmflix.data.model.CharacterQueryDataModel
import com.sanani.rmflix.data.model.NetworkResultDataModel
import com.sanani.rmflix.data.model.response.CharacterListResponse
import com.sanani.rmflix.data.service.CharacterService
import com.sanani.rmflix.extensions.map
import com.sanani.rmflix.mapper.toDataModel
import com.sanani.rmflix.network.ApiResponseHandler
import com.sanani.rmflix.network.HttpErrorHandler
import javax.inject.Inject

class CharacterRemoteDataSource @Inject constructor(
    private val characterService: CharacterService,
    private val responseHandler: ApiResponseHandler,
) {

    suspend fun fetchCharacters(query: CharacterQueryDataModel): NetworkResultDataModel<CharacterPageDataModel> =
        responseHandler.handle(errorHandler = nothingHereAsEmpty) {
            characterService.getCharacters(page = query.page, name = query.name, status = query.status)
        }.map { it.toDataModel() }

    private companion object {
        const val NOTHING_HERE = "There is nothing here"

        // the api answers 404 when a search has no matches, that is just an empty list
        val nothingHereAsEmpty = HttpErrorHandler { code, errorBody ->
            if (code == 404 && errorBody?.contains(NOTHING_HERE) == true) CharacterListResponse.empty() else null
        }
    }
}
