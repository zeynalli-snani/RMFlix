package com.sanani.rmflix.presentation.screen.login

import com.sanani.rmflix.domain.interactor.AuthenticatorImpl
import com.sanani.rmflix.fake.FakeAccountRepository
import com.sanani.rmflix.fake.TestData
import com.sanani.rmflix.presentation.reducer.LoginReducer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeAccountRepository()
    private val authenticator = AuthenticatorImpl(repository)

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun wrongCredentialsKeepUserOnLogin() = runTest(dispatcher) {
        authenticator.register(TestData.validForm)
        val viewModel = LoginViewModel(authenticator, LoginReducer())
        val effects = mutableListOf<LoginEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.collect { effects += it } }

        viewModel.onAction(LoginAction.EmailChanged("sanani@test.com"))
        viewModel.onAction(LoginAction.PasswordChanged("wrongpass"))
        viewModel.onAction(LoginAction.LogInClicked)
        advanceUntilIdle()

        assertEquals(LoginFormError.WrongCredentials, viewModel.state.value.formError)
        assertFalse(viewModel.state.value.isSubmitting)
        assertTrue(effects.isEmpty())
        assertFalse(repository.sessionActive)
    }

    @Test
    fun correctCredentialsSaveSessionAndOpenMain() = runTest(dispatcher) {
        authenticator.register(TestData.validForm)
        val viewModel = LoginViewModel(authenticator, LoginReducer())
        val effects = mutableListOf<LoginEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.collect { effects += it } }

        viewModel.onAction(LoginAction.EmailChanged(" sanani@test.com "))
        viewModel.onAction(LoginAction.PasswordChanged("pass1234"))
        viewModel.onAction(LoginAction.LogInClicked)
        advanceUntilIdle()

        assertEquals(listOf<LoginEffect>(LoginEffect.OpenMain), effects)
        assertTrue(repository.sessionActive)
    }

    @Test
    fun createAccountOpensRegistration() = runTest(dispatcher) {
        val viewModel = LoginViewModel(authenticator, LoginReducer())
        val effects = mutableListOf<LoginEffect>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.effects.collect { effects += it } }

        viewModel.onAction(LoginAction.CreateAccountClicked)
        advanceUntilIdle()

        assertEquals(listOf<LoginEffect>(LoginEffect.OpenRegistration), effects)
    }
}
