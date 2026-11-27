package com.sanani.rmflix.presentation.auth.register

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
import com.sanani.rmflix.domain.model.ValidationErrorDomainModel
import com.sanani.rmflix.presentation.component.CollectEffects
import com.sanani.rmflix.presentation.component.FormTextField
import com.sanani.rmflix.presentation.mapper.toMessageRes
import com.sanani.rmflix.presentation.theme.RmflixTheme

// entry point, wires the view model and navigation
@Composable
fun RegisterScreen(
    onRegistered: () -> Unit,
    viewModel: RegisterViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            RegisterEffect.NavigateToLogin -> onRegistered()
        }
    }
    RegisterContent(state = state, onAction = viewModel::onAction)
}

@Composable
fun RegisterContent(
    state: RegisterState,
    onAction: (RegisterAction) -> Unit,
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
        ) {
            Column(
                modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(stringResource(R.string.register_title), style = MaterialTheme.typography.headlineMedium)
                Text(
                    stringResource(R.string.register_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(16.dp))

                FormTextField(
                    value = state.name,
                    onValueChange = { onAction(RegisterAction.NameChanged(it)) },
                    label = stringResource(R.string.field_name),
                    errorMessage = state.errorMessageFor(AccountFieldDomainModel.Name),
                    enabled = !state.isSubmitting,
                )
                FormTextField(
                    value = state.surname,
                    onValueChange = { onAction(RegisterAction.SurnameChanged(it)) },
                    label = stringResource(R.string.field_surname),
                    errorMessage = state.errorMessageFor(AccountFieldDomainModel.Surname),
                    enabled = !state.isSubmitting,
                )
                FormTextField(
                    value = state.age,
                    onValueChange = { onAction(RegisterAction.AgeChanged(it)) },
                    label = stringResource(R.string.field_age),
                    errorMessage = state.errorMessageFor(AccountFieldDomainModel.Age),
                    keyboardType = KeyboardType.Number,
                    enabled = !state.isSubmitting,
                )
                FormTextField(
                    value = state.email,
                    onValueChange = { onAction(RegisterAction.EmailChanged(it)) },
                    label = stringResource(R.string.field_email),
                    errorMessage = state.errorMessageFor(AccountFieldDomainModel.Email),
                    keyboardType = KeyboardType.Email,
                    enabled = !state.isSubmitting,
                )
                FormTextField(
                    value = state.password,
                    onValueChange = { onAction(RegisterAction.PasswordChanged(it)) },
                    label = stringResource(R.string.field_password),
                    errorMessage = state.errorMessageFor(AccountFieldDomainModel.Password),
                    isPassword = true,
                    imeAction = ImeAction.Done,
                    enabled = !state.isSubmitting,
                    onImeAction = { onAction(RegisterAction.SubmitClicked) },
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
                    onClick = { onAction(RegisterAction.SubmitClicked) },
                    enabled = state.canSubmit,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (state.isSubmitting) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    } else {
                        Text(stringResource(R.string.action_register))
                    }
                }
            }
        }
    }
}

@Composable
private fun RegisterState.errorMessageFor(field: AccountFieldDomainModel): String? =
    fieldErrors[field]?.let { stringResource(it.toMessageRes()) }

@Preview(showBackground = true, name = "Register - filled")
@Composable
private fun RegisterContentPreview() {
    RmflixTheme {
        RegisterContent(
            state = RegisterState(name = "Sanani", surname = "Zeynalli", age = "22", email = "sanani@test.com", password = "pass1234"),
            onAction = {},
        )
    }
}

@Preview(showBackground = true, name = "Register - errors")
@Composable
private fun RegisterContentErrorsPreview() {
    RmflixTheme {
        RegisterContent(
            state = RegisterState(
                name = " ",
                age = "-3",
                email = "sanani@",
                password = "pass",
                fieldErrors = mapOf(
                    AccountFieldDomainModel.Name to ValidationErrorDomainModel.NameRequired,
                    AccountFieldDomainModel.Surname to ValidationErrorDomainModel.SurnameRequired,
                    AccountFieldDomainModel.Age to ValidationErrorDomainModel.InvalidAge,
                    AccountFieldDomainModel.Email to ValidationErrorDomainModel.InvalidEmail,
                    AccountFieldDomainModel.Password to ValidationErrorDomainModel.PasswordTooShort,
                ),
            ),
            onAction = {},
        )
    }
}
