package com.sanani.rmflix.presentation.main.home

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.sanani.rmflix.R
import com.sanani.rmflix.domain.model.CharacterDomainModel
import com.sanani.rmflix.domain.model.CharacterStatusDomainModel
import com.sanani.rmflix.domain.model.StatusFilterDomainModel
import com.sanani.rmflix.domain.model.StatusOrderDomainModel
import com.sanani.rmflix.presentation.mapper.asString
import com.sanani.rmflix.presentation.mapper.toLabelRes

@Composable
fun HomeSearchControls(
    query: String,
    filter: StatusFilterDomainModel,
    order: StatusOrderDomainModel,
    onAction: (HomeAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val focusManager = LocalFocusManager.current
    Column(
        modifier = modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        OutlinedTextField(
            value = query,
            onValueChange = { onAction(HomeAction.QueryChanged(it)) },
            label = { Text(stringResource(R.string.search_by_name)) },
            leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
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
            selected = filter,
            optionLabel = { stringResource(it.toLabelRes()) },
            onSelected = { onAction(HomeAction.FilterSelected(it)) },
        )
        ChoiceRow(
            label = stringResource(R.string.status_order_label),
            options = StatusOrderDomainModel.entries,
            selected = order,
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
fun CharacterGrid(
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

@Composable
fun CharacterCard(
    character: CharacterDomainModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val placeholder = painterResource(R.drawable.ic_character_placeholder)
    Card(onClick = onClick, modifier = modifier) {
        AsyncImage(
            model = character.imageUrl,
            contentDescription = character.name,
            placeholder = placeholder,
            error = placeholder,
            fallback = placeholder,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(1f),
        )
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = character.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            StatusIndicator(status = character.status)
        }
    }
}

@Composable
fun StatusIndicator(status: CharacterStatusDomainModel, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(status.indicatorColor()),
        )
        Text(
            text = stringResource(status.toLabelRes()),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 6.dp),
        )
    }
}

@Composable
private fun CharacterStatusDomainModel.indicatorColor(): Color = when (this) {
    CharacterStatusDomainModel.Alive -> MaterialTheme.colorScheme.primary
    CharacterStatusDomainModel.Dead -> MaterialTheme.colorScheme.error
    CharacterStatusDomainModel.Unknown -> MaterialTheme.colorScheme.outline
}

// next page loading, next page error with retry, or the load more button
@Composable
private fun PagingFooter(state: HomeState, onAction: (HomeAction) -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
        when {
            state.isNextPageLoading -> {
                val description = stringResource(R.string.loading_more_characters)
                CircularProgressIndicator(modifier = Modifier.semantics { contentDescription = description })
            }
            state.nextPageError != null -> Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = stringResource(R.string.next_page_failed) + " " + state.nextPageError.asString(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
                Button(onClick = { onAction(HomeAction.RetryNextPageClicked) }) { Text(stringResource(R.string.action_retry)) }
            }
            state.nextCursor != null -> OutlinedButton(
                onClick = { onAction(HomeAction.LoadMoreClicked) },
                enabled = state.canLoadMore,
            ) {
                Text(stringResource(R.string.action_load_more))
            }
        }
    }
}

private const val PAGING_FOOTER_KEY = "paging_footer"
