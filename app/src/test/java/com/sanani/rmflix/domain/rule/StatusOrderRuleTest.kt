package com.sanani.rmflix.domain.rule

import com.sanani.rmflix.domain.model.CharacterStatusDomainModel.Alive
import com.sanani.rmflix.domain.model.CharacterStatusDomainModel.Dead
import com.sanani.rmflix.domain.model.CharacterStatusDomainModel.Unknown
import com.sanani.rmflix.domain.model.StatusFilterDomainModel
import com.sanani.rmflix.domain.model.StatusOrderDomainModel
import org.junit.Assert.assertEquals
import org.junit.Test

class StatusOrderRuleTest {

    private val rule = StatusOrderRule()

    @Test
    fun allWithAliveFirst() {
        assertEquals(listOf(Alive, Dead, Unknown), rule.statusGroups(StatusFilterDomainModel.All, StatusOrderDomainModel.AliveFirst))
    }

    @Test
    fun allWithDeadFirst() {
        assertEquals(listOf(Dead, Alive, Unknown), rule.statusGroups(StatusFilterDomainModel.All, StatusOrderDomainModel.DeadFirst))
    }

    // order has no visible effect when only one status is selected
    @Test
    fun singleStatusFilterIgnoresOrder() {
        StatusOrderDomainModel.entries.forEach { order ->
            assertEquals(listOf(Alive), rule.statusGroups(StatusFilterDomainModel.Alive, order))
            assertEquals(listOf(Dead), rule.statusGroups(StatusFilterDomainModel.Dead, order))
        }
    }
}
