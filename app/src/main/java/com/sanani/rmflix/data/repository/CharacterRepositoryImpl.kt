package com.sanani.rmflix.data.repository

import com.sanani.rmflix.data.model.CharacterQueryDataModel
import com.sanani.rmflix.data.model.NetworkResultDataModel
import com.sanani.rmflix.data.remote.CharacterRemoteDataSource
import com.sanani.rmflix.domain.model.PageCursorDomainModel
import com.sanani.rmflix.domain.model.StatusPageDomainModel
import com.sanani.rmflix.domain.repository.CharacterRepository
import com.sanani.rmflix.exception.CharacterBrowsingException
import com.sanani.rmflix.mapper.toDomainModel
import com.sanani.rmflix.mapper.toException
import com.sanani.rmflix.mapper.toQueryValue
import javax.inject.Inject

class CharacterRepositoryImpl @Inject constructor(
    private val remoteDataSource: CharacterRemoteDataSource,
) : CharacterRepository {

    override suspend fun getStatusPage(name: String, cursor: PageCursorDomainModel): StatusPageDomainModel {
        val query = CharacterQueryDataModel(
            name = name.trim().ifBlank { null },
            status = cursor.status.toQueryValue(),
            page = cursor.page,
        )
        return when (val result = remoteDataSource.fetchCharacters(query)) {
            is NetworkResultDataModel.Success -> result.data.toDomainModel()
            is NetworkResultDataModel.Failure -> throw CharacterBrowsingException(cursor, result.failure.toException())
        }
    }
}
