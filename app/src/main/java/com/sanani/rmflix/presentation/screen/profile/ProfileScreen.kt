package com.sanani.rmflix.presentation.screen.profile

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.sanani.rmflix.R
import com.sanani.rmflix.presentation.utils.CollectEffects
import com.sanani.rmflix.presentation.composable.LoadingIndicator
import com.sanani.rmflix.presentation.theme.RmflixTheme
import kotlinx.coroutines.launch
import java.io.File

// entry point, owns the photo picker, snackbars and the logout navigation
@Composable
fun ProfileScreen(
    onLoggedOut: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current

    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        viewModel.onAction(ProfileAction.PhotoPicked(uri?.toString()))
    }

    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            ProfileEffect.LaunchPhotoPicker -> try {
                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            } catch (e: ActivityNotFoundException) {
                viewModel.onAction(ProfileAction.PhotoPickerUnavailable)
            }
            is ProfileEffect.ShowMessage -> scope.launch { snackbarHostState.showSnackbar(resources.getString(effect.messageRes)) }
            ProfileEffect.NavigateToRegistration -> onLoggedOut()
        }
    }

    // leaving the tab or recreating the screen hides the password again
    DisposableEffect(viewModel) {
        onDispose { viewModel.onAction(ProfileAction.ScreenLeft) }
    }

    ProfileContent(state = state, snackbarHostState = snackbarHostState, onAction = viewModel::onAction)
}

@Composable
fun ProfileContent(
    state: ProfileState,
    snackbarHostState: SnackbarHostState,
    onAction: (ProfileAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        contentWindowInsets = WindowInsets(0),
    ) { innerPadding ->
        val contentModifier = Modifier.fillMaxSize().padding(innerPadding)
        val profile = state.profile
        when {
            state.isLoading -> LoadingIndicator(stringResource(R.string.nav_profile), contentModifier)
            profile == null -> Column(
                modifier = contentModifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(stringResource(R.string.error_profile_load_failed), color = MaterialTheme.colorScheme.error)
                Button(onClick = { onAction(ProfileAction.RetryClicked) }) { Text(stringResource(R.string.action_retry)) }
            }
            else -> ProfileDetails(state = state, profile = profile, onAction = onAction, modifier = contentModifier)
        }
    }

    if (state.isLogoutDialogVisible) {
        AlertDialog(
            onDismissRequest = { onAction(ProfileAction.LogOutDismissed) },
            title = { Text(stringResource(R.string.logout_dialog_title)) },
            text = { Text(stringResource(R.string.logout_dialog_message)) },
            confirmButton = {
                TextButton(onClick = { onAction(ProfileAction.LogOutConfirmed) }) { Text(stringResource(R.string.action_log_out)) }
            },
            dismissButton = {
                TextButton(onClick = { onAction(ProfileAction.LogOutDismissed) }) { Text(stringResource(R.string.action_cancel)) }
            },
        )
    }
}

// photo, name, surname, age, email, password and log out, in this order
@Composable
private fun ProfileDetails(
    state: ProfileState,
    profile: ProfileUiModel,
    onAction: (ProfileAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ProfilePhoto(
                photoPath = profile.photoPath,
                isSaving = state.isSavingPhoto,
                onClick = { onAction(ProfileAction.ChangePhotoClicked) },
            )
            TextButton(onClick = { onAction(ProfileAction.ChangePhotoClicked) }, enabled = !state.isSavingPhoto) {
                Text(stringResource(if (state.hasPhoto) R.string.action_change_photo else R.string.action_add_photo))
            }
            Spacer(Modifier.height(8.dp))

            ProfileField(stringResource(R.string.field_name), profile.name)
            ProfileField(stringResource(R.string.field_surname), profile.surname)
            ProfileField(stringResource(R.string.field_age), profile.age)
            ProfileField(stringResource(R.string.field_email), profile.email)
            PasswordField(
                password = profile.password,
                isVisible = state.isPasswordVisible,
                onToggle = { onAction(ProfileAction.PasswordVisibilityToggled) },
            )

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = { onAction(ProfileAction.LogOutClicked) },
                enabled = !state.isLoggingOut,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.action_log_out))
            }
        }
    }
}

@Composable
private fun ProfilePhoto(photoPath: String?, isSaving: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(120.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(enabled = !isSaving, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        // the placeholder also shows if a saved photo can no longer be decoded
        var loadFailed by remember(photoPath) { mutableStateOf(false) }
        if (photoPath == null || loadFailed) {
            Icon(
                painter = painterResource(R.drawable.ic_person),
                contentDescription = stringResource(R.string.profile_photo),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(64.dp),
            )
        } else {
            AsyncImage(
                model = File(photoPath),
                contentDescription = stringResource(R.string.profile_photo),
                contentScale = ContentScale.Crop,
                onError = { loadFailed = true },
                modifier = Modifier.fillMaxSize(),
            )
        }
        if (isSaving) CircularProgressIndicator()
    }
}

@Composable
private fun ProfileField(label: String, value: String, trailing: @Composable (() -> Unit)? = null) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.bodyLarge)
            }
            trailing?.invoke()
        }
        HorizontalDivider()
    }
}

@Composable
private fun PasswordField(password: String, isVisible: Boolean, onToggle: () -> Unit) {
    ProfileField(
        label = stringResource(R.string.field_password),
        value = if (isVisible) password else MASKED_PASSWORD,
        trailing = {
            TextButton(onClick = onToggle) {
                Text(stringResource(if (isVisible) R.string.action_hide_password else R.string.action_show_password))
            }
        },
    )
}

// fixed length so the mask does not reveal the real password length
private const val MASKED_PASSWORD = "••••••••"

private val previewProfile = ProfileUiModel(
    name = "Sanani",
    surname = "Zeynalli",
    age = "22",
    email = "sanani@test.com",
    password = "pass1234",
    photoPath = null,
)

@Preview(showBackground = true, name = "Profile")
@Composable
private fun ProfileContentPreview() {
    RmflixTheme {
        ProfileContent(
            state = ProfileState(profile = previewProfile, isLoading = false),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {},
        )
    }
}

@Preview(showBackground = true, name = "Profile - logout dialog")
@Composable
private fun ProfileContentLogoutPreview() {
    RmflixTheme {
        ProfileContent(
            state = ProfileState(profile = previewProfile, isLoading = false, isPasswordVisible = true, isLogoutDialogVisible = true),
            snackbarHostState = remember { SnackbarHostState() },
            onAction = {},
        )
    }
}
