package com.sanani.rmflix.data.service

import com.sanani.rmflix.data.model.response.CharacterListResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface CharacterService {

    @GET("character")
    suspend fun getCharacters(
        @Query("page") page: Int?,
        @Query("name") name: String?,
        @Query("status") status: String?,
    ): Response<CharacterListResponse>
}
