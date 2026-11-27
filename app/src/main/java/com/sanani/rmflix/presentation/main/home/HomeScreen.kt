package com.sanani.rmflix.presentation.main.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sanani.rmflix.R
import com.sanani.rmflix.domain.model.CharacterDomainModel
import com.sanani.rmflix.domain.model.CharacterStatusDomainModel
import com.sanani.rmflix.domain.model.PageCursorDomainModel
import com.sanani.rmflix.presentation.component.CollectEffects
import com.sanani.rmflix.presentation.component.ErrorContent
import com.sanani.rmflix.presentation.component.LoadingContent
import com.sanani.rmflix.presentation.component.MessageContent
import com.sanani.rmflix.presentation.mapper.asString
import com.sanani.rmflix.presentation.theme.RmflixTheme

// entry point, owns the grid scroll state so it survives the details sheet
@Composable
fun HomeScreen(viewModel: HomeViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val gridState = rememberLazyGridState()
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            HomeEffect.ScrollToTop -> gridState.requestScrollToItem(0)
        }
    }
    HomeContent(state = state, gridState = gridState, onAction = viewModel::onAction)
}

@Composable
fun HomeContent(
    state: HomeState,
    gridState: LazyGridState,
    onAction: (HomeAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier, contentWindowInsets = WindowInsets(0)) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            HomeSearchControls(
                query = state.query,
                filter = state.filter,
                order = state.order,
                onAction = onAction,
                modifier = Modifier.fillMaxWidth(),
            )
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val contentModifier = Modifier.fillMaxSize()
                when {
                    state.isInitialLoading -> LoadingContent(stringResource(R.string.loading_characters), contentModifier)
                    state.initialError != null -> ErrorContent(
                        message = state.initialError.asString(),
                        onRetry = { onAction(HomeAction.RetryClicked) },
                        modifier = contentModifier,
                    )
                    state.isEmpty -> MessageContent(stringResource(R.string.no_characters_found), contentModifier)
                    else -> CharacterGrid(state = state, gridState = gridState, onAction = onAction, modifier = contentModifier)
                }
            }
        }
        state.selectedCharacter?.let { details ->
            CharacterDetailsSheet(details = details, onDismiss = { onAction(HomeAction.DetailsDismissed) })
        }
    }
}

private val previewCharacters = listOf(
    CharacterDomainModel(1, "Rick Sanchez", CharacterStatusDomainModel.Alive, "Human", "Male", "Earth (C-137)", "Citadel of Ricks", null),
    CharacterDomainModel(2, "Morty Smith", CharacterStatusDomainModel.Alive, "Human", "Male", null, "Citadel of Ricks", null),
    CharacterDomainModel(8, "Adjudicator Rick", CharacterStatusDomainModel.Dead, "Human", "Male", null, "Citadel of Ricks", null),
    CharacterDomainModel(6, "Abadango Cluster Princess", CharacterStatusDomainModel.Unknown, "Alien", "Female", null, null, null),
)

@Preview(showBackground = true, name = "Home - results")
@Composable
private fun HomeContentPreview() {
    RmflixTheme {
        HomeContent(
            state = HomeState(
                query = "rick",
                characters = previewCharacters,
                nextCursor = PageCursorDomainModel(CharacterStatusDomainModel.Alive, 2),
            ),
            gridState = rememberLazyGridState(),
            onAction = {},
        )
    }
}

@Preview(showBackground = true, name = "Home - empty")
@Composable
private fun HomeContentEmptyPreview() {
    RmflixTheme {
        HomeContent(state = HomeState(query = "sanani"), gridState = rememberLazyGridState(), onAction = {})
    }
}
