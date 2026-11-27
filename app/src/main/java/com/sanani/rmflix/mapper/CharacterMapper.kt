package com.sanani.rmflix.mapper

import com.sanani.rmflix.data.model.CharacterDataModel
import com.sanani.rmflix.data.model.CharacterPageDataModel
import com.sanani.rmflix.data.model.response.CharacterListResponse
import com.sanani.rmflix.data.model.response.CharacterResponse
import com.sanani.rmflix.domain.model.CharacterDomainModel
import com.sanani.rmflix.domain.model.CharacterStatusDomainModel
import com.sanani.rmflix.domain.model.StatusPageDomainModel

// response to data, items without an id cannot be keyed so they are dropped
fun CharacterListResponse.toDataModel(): CharacterPageDataModel = CharacterPageDataModel(
    characters = results.orEmpty().mapNotNull { it.toDataModel() },
    hasNextPage = !info?.next.isNullOrBlank(),
)

fun CharacterResponse.toDataModel(): CharacterDataModel? {
    val characterId = id ?: return null
    return CharacterDataModel(
        id = characterId,
        name = name.orEmpty(),
        status = status,
        species = species,
        gender = gender,
        originName = origin?.name,
        locationName = location?.name,
        imageUrl = image,
    )
}

// data to domain
fun CharacterPageDataModel.toDomainModel(): StatusPageDomainModel = StatusPageDomainModel(
    characters = characters.map { it.toDomainModel() },
    hasNextPage = hasNextPage,
)

fun CharacterDataModel.toDomainModel(): CharacterDomainModel = CharacterDomainModel(
    id = id,
    name = name,
    status = status.toCharacterStatus(),
    species = species,
    gender = gender,
    origin = originName,
    location = locationName,
    imageUrl = imageUrl,
)

fun String?.toCharacterStatus(): CharacterStatusDomainModel = when (this?.trim()?.lowercase()) {
    "alive" -> CharacterStatusDomainModel.Alive
    "dead" -> CharacterStatusDomainModel.Dead
    else -> CharacterStatusDomainModel.Unknown
}

// domain to the value the api expects in the status query
fun CharacterStatusDomainModel.toQueryValue(): String = when (this) {
    CharacterStatusDomainModel.Alive -> "alive"
    CharacterStatusDomainModel.Dead -> "dead"
    CharacterStatusDomainModel.Unknown -> "unknown"
}
