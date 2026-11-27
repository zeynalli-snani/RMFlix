package com.sanani.rmflix.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.sanani.rmflix.R
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data object ProfileRoute

// destinations shown in the bottom navigation bar
enum class TopLevelDestination(
    val route: Any,
    @StringRes val labelRes: Int,
    @DrawableRes val iconRes: Int,
) {
    Home(HomeRoute, R.string.nav_home, R.drawable.ic_home),
    Profile(ProfileRoute, R.string.nav_profile, R.drawable.ic_person),
}
