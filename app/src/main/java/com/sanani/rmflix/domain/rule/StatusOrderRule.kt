package com.sanani.rmflix.domain.rule

import com.sanani.rmflix.domain.model.CharacterStatusDomainModel
import com.sanani.rmflix.domain.model.StatusFilterDomainModel
import com.sanani.rmflix.domain.model.StatusOrderDomainModel
import javax.inject.Inject

class StatusOrderRule @Inject constructor() {

    // status groups to page through, in the order they should appear
    fun statusGroups(filter: StatusFilterDomainModel, order: StatusOrderDomainModel): List<CharacterStatusDomainModel> {
        val ordered = when (order) {
            StatusOrderDomainModel.AliveFirst -> ALIVE_FIRST
            StatusOrderDomainModel.DeadFirst -> DEAD_FIRST
        }
        return ordered.filter { it in filter.includedStatuses() }
    }

    private fun StatusFilterDomainModel.includedStatuses(): Set<CharacterStatusDomainModel> = when (this) {
        StatusFilterDomainModel.All -> CharacterStatusDomainModel.entries.toSet()
        StatusFilterDomainModel.Alive -> setOf(CharacterStatusDomainModel.Alive)
        StatusFilterDomainModel.Dead -> setOf(CharacterStatusDomainModel.Dead)
    }

    private companion object {
        val ALIVE_FIRST = listOf(CharacterStatusDomainModel.Alive, CharacterStatusDomainModel.Dead, CharacterStatusDomainModel.Unknown)
        val DEAD_FIRST = listOf(CharacterStatusDomainModel.Dead, CharacterStatusDomainModel.Alive, CharacterStatusDomainModel.Unknown)
    }
}
