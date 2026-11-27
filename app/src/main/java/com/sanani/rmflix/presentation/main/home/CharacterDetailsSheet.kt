package com.sanani.rmflix.presentation.main.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.sanani.rmflix.R
import com.sanani.rmflix.domain.model.CharacterStatusDomainModel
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
            .padding(start = 16.dp, end = 16.dp, bottom = 24.dp),
    ) {
        // wide banner image, top aligned so faces are not cropped
        AsyncImage(
            model = details.imageUrl,
            contentDescription = details.name,
            placeholder = placeholder,
            error = placeholder,
            fallback = placeholder,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(IMAGE_ASPECT_RATIO)
                .clip(MaterialTheme.shapes.extraLarge),
        )
        Spacer(Modifier.height(12.dp))
        Text(details.name, style = MaterialTheme.typography.headlineSmall)
        StatusIndicator(status = details.status, modifier = Modifier.padding(top = 4.dp))
        Spacer(Modifier.height(12.dp))

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                InfoRow(stringResource(R.string.detail_species), details.species ?: fallback)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                InfoRow(stringResource(R.string.detail_gender), details.gender ?: fallback)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                InfoRow(stringResource(R.string.detail_origin), details.origin ?: fallback)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                InfoRow(stringResource(R.string.detail_location), details.location ?: fallback)
            }
        }
    }
}

// label on the left, value on the right, one compact line each
@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f),
        )
    }
}

private const val IMAGE_ASPECT_RATIO = 1.3f

@Preview(showBackground = true, name = "Character details")
@Composable
private fun CharacterDetailsContentPreview() {
    RmflixTheme {
        CharacterDetailsContent(
            details = CharacterDetailsUiModel(
                id = 4,
                name = "Beth Smith",
                imageUrl = null,
                status = CharacterStatusDomainModel.Alive,
                species = "Human",
                gender = "Female",
                origin = "Earth (C-137)",
                location = null,
            ),
        )
    }
}
