package com.sanani.rmflix.presentation.mapper

import androidx.annotation.StringRes
import com.sanani.rmflix.R
import com.sanani.rmflix.domain.model.StatusFilterDomainModel
import com.sanani.rmflix.domain.model.StatusOrderDomainModel

// the typed text becomes the name query, so "rick " and "rick" are the same search
fun String.toSearchQuery(): String = trim()

@StringRes
fun StatusFilterDomainModel.toLabelRes(): Int = when (this) {
    StatusFilterDomainModel.All -> R.string.filter_all
    StatusFilterDomainModel.Alive -> R.string.filter_alive
    StatusFilterDomainModel.Dead -> R.string.filter_dead
}

@StringRes
fun StatusOrderDomainModel.toLabelRes(): Int = when (this) {
    StatusOrderDomainModel.AliveFirst -> R.string.order_alive_first
    StatusOrderDomainModel.DeadFirst -> R.string.order_dead_first
}
