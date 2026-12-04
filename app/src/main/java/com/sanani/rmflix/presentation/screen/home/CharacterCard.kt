package com.sanani.rmflix.presentation.screen.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.sanani.rmflix.R
import com.sanani.rmflix.domain.model.CharacterDomainModel
import com.sanani.rmflix.domain.model.CharacterStatusDomainModel
import com.sanani.rmflix.presentation.mapper.toLabelRes
import com.sanani.rmflix.presentation.theme.RmflixTheme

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

// colored dot plus the status text, used on cards and in the details sheet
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

@Preview(showBackground = true, name = "Character card")
@Composable
private fun CharacterCardPreview() {
    RmflixTheme {
        CharacterCard(
            character = CharacterDomainModel(1, "Rick Sanchez", CharacterStatusDomainModel.Alive, "Human", "Male", null, null, null),
            onClick = {},
            modifier = Modifier.size(180.dp, 240.dp),
        )
    }
}
