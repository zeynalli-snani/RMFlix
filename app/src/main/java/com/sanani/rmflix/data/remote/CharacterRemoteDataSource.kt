package com.sanani.rmflix.data.remote

import com.sanani.rmflix.data.model.CharacterPageDataModel
import com.sanani.rmflix.data.model.CharacterQueryDataModel
import com.sanani.rmflix.data.model.NetworkResultDataModel
import com.sanani.rmflix.data.model.response.CharacterListResponse
import com.sanani.rmflix.data.service.CharacterService
import com.sanani.rmflix.mapper.toDataModel
import com.sanani.rmflix.network.handleRetrofitCall
import javax.inject.Inject

class CharacterRemoteDataSource @Inject constructor(
    private val characterService: CharacterService,
) {

    suspend fun fetchCharacters(query: CharacterQueryDataModel): NetworkResultDataModel<CharacterPageDataModel> {
        val result = handleRetrofitCall(onHttpError = ::nothingHereAsEmpty) {
            characterService.getCharacters(page = query.page, name = query.name, status = query.status)
        }
        return when (result) {
            is NetworkResultDataModel.Success -> NetworkResultDataModel.Success(result.data.toDataModel())
            is NetworkResultDataModel.Failure -> result
        }
    }

    // the api answers 404 when a search has no matches, that is just an empty list
    private fun nothingHereAsEmpty(code: Int, errorBody: String?): CharacterListResponse? =
        if (code == 404 && errorBody?.contains(NOTHING_HERE) == true) CharacterListResponse.empty() else null

    private companion object {
        const val NOTHING_HERE = "There is nothing here"
    }
}
