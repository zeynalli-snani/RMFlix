package com.sanani.rmflix.mapper

import com.sanani.rmflix.data.model.response.CharacterListResponse
import com.sanani.rmflix.data.model.response.CharacterResponse
import com.sanani.rmflix.data.model.response.InfoResponse
import com.sanani.rmflix.domain.model.CharacterStatusDomainModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CharacterMapperTest {

    private fun response(id: Int?, status: String?) =
        CharacterResponse(id, "Rick", status, null, null, null, null, null, null)

    @Test
    fun nextLinkMeansAnotherPage() {
        val withNext = CharacterListResponse(InfoResponse(1, 2, "https://rickandmortyapi.com/api/character?page=2", null), emptyList())
        val lastPage = CharacterListResponse(InfoResponse(1, 1, null, null), emptyList())

        assertTrue(withNext.toDataModel().hasNextPage)
        assertFalse(lastPage.toDataModel().hasNextPage)
        assertFalse(CharacterListResponse.empty().toDataModel().hasNextPage)
    }

    // characters without an id cannot be keyed in the grid
    @Test
    fun itemsWithoutIdAreDropped() {
        val page = CharacterListResponse(null, listOf(response(1, "Alive"), response(null, "Dead"))).toDataModel()
        assertEquals(listOf(1), page.characters.map { it.id })
    }

    @Test
    fun statusParsingIsNullSafe() {
        assertEquals(CharacterStatusDomainModel.Alive, "Alive".toCharacterStatus())
        assertEquals(CharacterStatusDomainModel.Dead, "dead".toCharacterStatus())
        assertEquals(CharacterStatusDomainModel.Unknown, "unknown".toCharacterStatus())
        assertEquals(CharacterStatusDomainModel.Unknown, null.toCharacterStatus())
    }
}
