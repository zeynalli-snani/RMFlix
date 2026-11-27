package com.sanani.rmflix.presentation.main.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.sanani.rmflix.R
import com.sanani.rmflix.presentation.model.CharacterDetailsUiModel
import com.sanani.rmflix.presentation.theme.RmflixTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CharacterDetailsSheet(details: CharacterDetailsUiModel, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
    ) {
        CharacterDetailsContent(details = details)
    }
}

@Composable
fun CharacterDetailsContent(details: CharacterDetailsUiModel, modifier: Modifier = Modifier) {
    val placeholder = painterResource(R.drawable.ic_character_placeholder)
    val fallback = stringResource(R.string.value_not_available)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AsyncImage(
            model = details.imageUrl,
            contentDescription = details.name,
            placeholder = placeholder,
            error = placeholder,
            fallback = placeholder,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(160.dp).clip(MaterialTheme.shapes.large),
        )
        Spacer(Modifier.height(16.dp))
        Text(details.name, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        DetailRow(stringResource(R.string.detail_status), stringResource(details.statusRes))
        DetailRow(stringResource(R.string.detail_species), details.species ?: fallback)
        DetailRow(stringResource(R.string.detail_gender), details.gender ?: fallback)
        DetailRow(stringResource(R.string.detail_origin), details.origin ?: fallback)
        DetailRow(stringResource(R.string.detail_location), details.location ?: fallback)
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    ListItem(
        overlineContent = { Text(label) },
        headlineContent = { Text(value) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
    )
}

@Preview(showBackground = true, name = "Character details")
@Composable
private fun CharacterDetailsContentPreview() {
    RmflixTheme {
        CharacterDetailsContent(
            details = CharacterDetailsUiModel(
                id = 1,
                name = "Rick Sanchez",
                imageUrl = null,
                statusRes = R.string.status_alive,
                species = "Human",
                gender = "Male",
                origin = null,
                location = "Citadel of Ricks",
            ),
        )
    }
}
