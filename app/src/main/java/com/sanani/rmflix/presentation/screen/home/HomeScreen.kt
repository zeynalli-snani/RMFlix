package com.sanani.rmflix.presentation.screen.home

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sanani.rmflix.R
import com.sanani.rmflix.domain.model.CharacterDomainModel
import com.sanani.rmflix.domain.model.CharacterStatusDomainModel
import com.sanani.rmflix.domain.model.PageCursorDomainModel
import com.sanani.rmflix.domain.model.StatusFilterDomainModel
import com.sanani.rmflix.domain.model.StatusOrderDomainModel
import com.sanani.rmflix.presentation.composable.LoadingIndicator
import com.sanani.rmflix.presentation.mapper.toLabelRes
import com.sanani.rmflix.presentation.theme.RmflixTheme
import com.sanani.rmflix.presentation.utils.CollectEffects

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
            SearchControls(state = state, onAction = onAction)
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                val contentModifier = Modifier.fillMaxSize()
                when {
                    state.isInitialLoading -> LoadingIndicator(stringResource(R.string.loading_characters), contentModifier)
                    state.initialErrorRes != null -> ErrorMessage(
                        message = stringResource(state.initialErrorRes),
                        onRetry = { onAction(HomeAction.RetryClicked) },
                        modifier = contentModifier,
                    )
                    state.isEmpty -> Box(contentModifier.padding(24.dp), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.no_characters_found), style = MaterialTheme.typography.bodyLarge)
                    }
                    else -> CharacterGrid(state = state, gridState = gridState, onAction = onAction, modifier = contentModifier)
                }
            }
        }
        state.selectedCharacter?.let { character ->
            CharacterDetailsSheet(character = character, onDismiss = { onAction(HomeAction.DetailsDismissed) })
        }
    }
}

@Composable
private fun SearchControls(state: HomeState, onAction: (HomeAction) -> Unit) {
    val focusManager = LocalFocusManager.current
    Column(
        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        OutlinedTextField(
            value = state.query,
            onValueChange = { onAction(HomeAction.QueryChanged(it)) },
            label = { Text(stringResource(R.string.search_by_name)) },
            leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
            trailingIcon = {
                if (state.query.isNotEmpty()) {
                    IconButton(onClick = { onAction(HomeAction.QueryChanged("")) }) {
                        Icon(painterResource(R.drawable.ic_close), contentDescription = stringResource(R.string.clear_search))
                    }
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
            modifier = Modifier.fillMaxWidth(),
        )
        ChoiceRow(
            label = stringResource(R.string.status_filter_label),
            options = StatusFilterDomainModel.entries,
            selected = state.filter,
            optionLabel = { stringResource(it.toLabelRes()) },
            onSelected = { onAction(HomeAction.FilterSelected(it)) },
        )
        ChoiceRow(
            label = stringResource(R.string.status_order_label),
            options = StatusOrderDomainModel.entries,
            selected = state.order,
            optionLabel = { stringResource(it.toLabelRes()) },
            onSelected = { onAction(HomeAction.OrderSelected(it)) },
        )
    }
}

// small left aligned chips, scrolls sideways on very narrow screens
@Composable
private fun <T> ChoiceRow(
    label: String,
    options: List<T>,
    selected: T,
    optionLabel: @Composable (T) -> String,
    onSelected: (T) -> Unit,
) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelected(option) },
                    label = { Text(optionLabel(option), maxLines = 1) },
                    leadingIcon = if (isSelected) {
                        { Icon(painterResource(R.drawable.ic_check), contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                    } else {
                        null
                    },
                )
            }
        }
    }
}

@Composable
private fun CharacterGrid(
    state: HomeState,
    gridState: LazyGridState,
    onAction: (HomeAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        state = gridState,
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier,
    ) {
        items(items = state.characters, key = { it.id }) { character ->
            CharacterCard(character = character, onClick = { onAction(HomeAction.CharacterClicked(character.id)) })
        }
        item(key = PAGING_FOOTER_KEY, span = { GridItemSpan(maxLineSpan) }) {
            PagingFooter(state = state, onAction = onAction)
        }
    }
}

// next page loading, next page error with retry, or the load more button
@Composable
private fun PagingFooter(state: HomeState, onAction: (HomeAction) -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
        when {
            state.isNextPageLoading -> LoadingIndicator(stringResource(R.string.loading_more_characters))
            state.nextPageErrorRes != null -> ErrorMessage(
                message = stringResource(R.string.next_page_failed) + " " + stringResource(state.nextPageErrorRes),
                onRetry = { onAction(HomeAction.RetryNextPageClicked) },
            )
            state.nextCursor != null -> OutlinedButton(
                onClick = { onAction(HomeAction.LoadMoreClicked) },
                enabled = state.canLoadMore,
            ) {
                Text(stringResource(R.string.action_load_more))
            }
        }
    }
}

@Composable
private fun ErrorMessage(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onRetry) { Text(stringResource(R.string.action_retry)) }
    }
}

private const val PAGING_FOOTER_KEY = "paging_footer"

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
