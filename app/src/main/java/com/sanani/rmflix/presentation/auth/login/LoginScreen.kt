package com.sanani.rmflix.presentation.auth.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.sanani.rmflix.R
import com.sanani.rmflix.domain.model.AccountFieldDomainModel
import com.sanani.rmflix.presentation.component.CollectEffects
import com.sanani.rmflix.presentation.component.FormTextField
import com.sanani.rmflix.presentation.mapper.toMessageRes
import com.sanani.rmflix.presentation.theme.RmflixTheme

// entry point, wires the view model and opens the next screens
@Composable
fun LoginScreen(
    onSignedIn: () -> Unit,
    onCreateAccount: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            LoginEffect.OpenMain -> onSignedIn()
            LoginEffect.OpenRegistration -> onCreateAccount()
        }
    }
    LoginContent(state = state, onAction = viewModel::onAction)
}

@Composable
fun LoginContent(
    state: LoginState,
    onAction: (LoginAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(stringResource(R.string.login_title), style = MaterialTheme.typography.headlineMedium)
                Text(
                    stringResource(R.string.login_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))

                FormTextField(
                    value = state.email,
                    onValueChange = { onAction(LoginAction.EmailChanged(it)) },
                    label = stringResource(R.string.field_email),
                    errorMessage = state.fieldErrors[AccountFieldDomainModel.Email]?.let { stringResource(it.toMessageRes()) },
                    keyboardType = KeyboardType.Email,
                    enabled = !state.isSubmitting,
                )
                FormTextField(
                    value = state.password,
                    onValueChange = { onAction(LoginAction.PasswordChanged(it)) },
                    label = stringResource(R.string.field_password),
                    errorMessage = state.fieldErrors[AccountFieldDomainModel.Password]?.let { stringResource(it.toMessageRes()) },
                    isPassword = true,
                    imeAction = ImeAction.Done,
                    enabled = !state.isSubmitting,
                    onImeAction = { onAction(LoginAction.LogInClicked) },
                )

                state.formError?.let { error ->
                    Text(
                        text = stringResource(error.toMessageRes()),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = { onAction(LoginAction.LogInClicked) },
                    enabled = state.canSubmit,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (state.isSubmitting) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text(stringResource(R.string.action_log_in))
                    }
                }
                OutlinedButton(
                    onClick = { onAction(LoginAction.CreateAccountClicked) },
                    enabled = !state.isSubmitting,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.action_create_account))
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Login")
@Composable
private fun LoginContentPreview() {
    RmflixTheme {
        LoginContent(state = LoginState(email = "sanani@test.com", password = "pass1234"), onAction = {})
    }
}

@Preview(showBackground = true, name = "Login - wrong credentials")
@Composable
private fun LoginContentErrorPreview() {
    RmflixTheme {
        LoginContent(
            state = LoginState(email = "sanani@test.com", password = "wrongpass", formError = LoginFormError.WrongCredentials),
            onAction = {},
        )
    }
}
