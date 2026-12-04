package com.sanani.rmflix.presentation.screen.registration

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.sanani.rmflix.presentation.composable.FormContainer
import com.sanani.rmflix.presentation.composable.FormTextField
import com.sanani.rmflix.presentation.mapper.toMessageRes
import com.sanani.rmflix.presentation.theme.RmflixTheme
import com.sanani.rmflix.presentation.utils.CollectEffects

// entry point, wires the view model and navigation
@Composable
fun RegistrationScreen(
    onRegistered: () -> Unit,
    viewModel: RegistrationViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    CollectEffects(viewModel.effects) { effect ->
        when (effect) {
            RegistrationEffect.NavigateToLogin -> onRegistered()
        }
    }
    RegistrationContent(state = state, onAction = viewModel::onAction)
}

@Composable
fun RegistrationContent(
    state: RegistrationState,
    onAction: (RegistrationAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    FormContainer(
        title = stringResource(R.string.register_title),
        subtitle = stringResource(R.string.register_subtitle),
        modifier = modifier,
    ) {
        FormTextField(
            value = state.name,
            onValueChange = { onAction(RegistrationAction.NameChanged(it)) },
            label = stringResource(R.string.field_name),
            errorMessage = state.errorMessageFor(AccountFieldDomainModel.Name),
            enabled = !state.isSubmitting,
        )
        FormTextField(
            value = state.surname,
            onValueChange = { onAction(RegistrationAction.SurnameChanged(it)) },
            label = stringResource(R.string.field_surname),
            errorMessage = state.errorMessageFor(AccountFieldDomainModel.Surname),
            enabled = !state.isSubmitting,
        )
        FormTextField(
            value = state.age,
            onValueChange = { onAction(RegistrationAction.AgeChanged(it)) },
            label = stringResource(R.string.field_age),
            errorMessage = state.errorMessageFor(AccountFieldDomainModel.Age),
            keyboardType = KeyboardType.Number,
            enabled = !state.isSubmitting,
        )
        FormTextField(
            value = state.email,
            onValueChange = { onAction(RegistrationAction.EmailChanged(it)) },
            label = stringResource(R.string.field_email),
            errorMessage = state.errorMessageFor(AccountFieldDomainModel.Email),
            keyboardType = KeyboardType.Email,
            enabled = !state.isSubmitting,
        )
        FormTextField(
            value = state.password,
            onValueChange = { onAction(RegistrationAction.PasswordChanged(it)) },
            label = stringResource(R.string.field_password),
            errorMessage = state.errorMessageFor(AccountFieldDomainModel.Password),
            isPassword = true,
            imeAction = ImeAction.Done,
            enabled = !state.isSubmitting,
            onImeAction = { onAction(RegistrationAction.SubmitClicked) },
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
            onClick = { onAction(RegistrationAction.SubmitClicked) },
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

@Composable
private fun RegistrationState.errorMessageFor(field: AccountFieldDomainModel): String? =
    fieldErrors[field]?.let { stringResource(it.toMessageRes()) }

@Preview(showBackground = true, name = "Registration - filled")
@Composable
private fun RegistrationContentPreview() {
    RmflixTheme {
        RegistrationContent(
            state = RegistrationState(name = "Sanani", surname = "Zeynalli", age = "22", email = "sanani@test.com", password = "pass1234"),
            onAction = {},
        )
    }
}

@Preview(showBackground = true, name = "Registration - errors")
@Composable
private fun RegistrationContentErrorsPreview() {
    RmflixTheme {
        RegistrationContent(
            state = RegistrationState(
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
