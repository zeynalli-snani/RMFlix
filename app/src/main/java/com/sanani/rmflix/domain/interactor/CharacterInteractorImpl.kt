package com.sanani.rmflix.domain.interactor

import com.sanani.rmflix.domain.model.CharacterPageDomainModel
import com.sanani.rmflix.domain.model.CharacterStatusDomainModel
import com.sanani.rmflix.domain.model.PageCursorDomainModel
import com.sanani.rmflix.domain.model.StatusFilterDomainModel
import com.sanani.rmflix.domain.model.StatusOrderDomainModel
import com.sanani.rmflix.domain.repository.CharacterRepository
import com.sanani.rmflix.extensions.runSuspendCatching
import javax.inject.Inject

class CharacterInteractorImpl @Inject constructor(
    private val characterRepository: CharacterRepository,
) : CharacterInteractor {

    override fun firstCursor(filter: StatusFilterDomainModel, order: StatusOrderDomainModel): PageCursorDomainModel =
        PageCursorDomainModel(status = statusGroups(filter, order).first(), page = FIRST_PAGE)

    override suspend fun loadPage(
        name: String,
        filter: StatusFilterDomainModel,
        order: StatusOrderDomainModel,
        cursor: PageCursorDomainModel,
    ): Result<CharacterPageDomainModel> = runSuspendCatching {
        val groups = statusGroups(filter, order)
        var page = characterRepository.getStatusPage(name, cursor)
        var next = nextCursor(cursor, page.hasNextPage, groups)

        // empty groups are skipped so load more never shows an empty step
        while (page.characters.isEmpty() && next != null) {
            val current = next
            page = characterRepository.getStatusPage(name, current)
            next = nextCursor(current, page.hasNextPage, groups)
        }
        CharacterPageDomainModel(page.characters, next)
    }

    // status groups to page through, in the order they should appear
    private fun statusGroups(filter: StatusFilterDomainModel, order: StatusOrderDomainModel): List<CharacterStatusDomainModel> {
        val ordered = when (order) {
            StatusOrderDomainModel.AliveFirst -> listOf(CharacterStatusDomainModel.Alive, CharacterStatusDomainModel.Dead, CharacterStatusDomainModel.Unknown)
            StatusOrderDomainModel.DeadFirst -> listOf(CharacterStatusDomainModel.Dead, CharacterStatusDomainModel.Alive, CharacterStatusDomainModel.Unknown)
        }
        return when (filter) {
            StatusFilterDomainModel.All -> ordered
            StatusFilterDomainModel.Alive -> listOf(CharacterStatusDomainModel.Alive)
            StatusFilterDomainModel.Dead -> listOf(CharacterStatusDomainModel.Dead)
        }
    }

    // finish the current status group before moving to the next one
    private fun nextCursor(
        current: PageCursorDomainModel,
        hasNextPage: Boolean,
        groups: List<CharacterStatusDomainModel>,
    ): PageCursorDomainModel? = if (hasNextPage) {
        current.copy(page = current.page + 1)
    } else {
        groups.getOrNull(groups.indexOf(current.status) + 1)?.let { PageCursorDomainModel(it, FIRST_PAGE) }
    }

    private companion object {
        const val FIRST_PAGE = 1
    }
}
