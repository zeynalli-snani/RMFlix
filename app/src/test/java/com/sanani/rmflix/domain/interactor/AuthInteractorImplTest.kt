package com.sanani.rmflix.domain.interactor

import com.sanani.rmflix.domain.model.AccountFieldDomainModel
import com.sanani.rmflix.domain.model.LoginResultDomainModel
import com.sanani.rmflix.domain.model.RegistrationResultDomainModel
import com.sanani.rmflix.domain.model.SessionStateDomainModel
import com.sanani.rmflix.domain.rule.AccountValidator
import com.sanani.rmflix.domain.rule.CredentialsMatcher
import com.sanani.rmflix.fake.FakeAccountRepository
import com.sanani.rmflix.fake.TestData
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthInteractorImplTest {

    private val repository = FakeAccountRepository()
    private val interactor = AuthInteractorImpl(repository, AccountValidator(), CredentialsMatcher())

    @Test
    fun registrationSavesAccountWithInactiveSession() = runTest {
        assertEquals(SessionStateDomainModel.NoAccount, interactor.getSessionState())

        assertEquals(RegistrationResultDomainModel.Success, interactor.register(TestData.validForm))

        assertEquals("sanani@test.com", repository.account?.email)
        assertFalse(repository.sessionActive)
        assertEquals(SessionStateDomainModel.SignedOut, interactor.getSessionState())
    }

    @Test
    fun invalidRegistrationSavesNothing() = runTest {
        val result = interactor.register(TestData.validForm.copy(email = "nope"))

        assertTrue(result is RegistrationResultDomainModel.Invalid)
        assertTrue(AccountFieldDomainModel.Email in (result as RegistrationResultDomainModel.Invalid).errors)
        assertNull(repository.account)
    }

    @Test
    fun secondRegistrationIsRejected() = runTest {
        interactor.register(TestData.validForm)
        assertEquals(RegistrationResultDomainModel.AccountAlreadyExists, interactor.register(TestData.validForm))
    }

    @Test
    fun saveFailureIsReported() = runTest {
        repository.failWrites = true
        assertEquals(RegistrationResultDomainModel.SaveFailed, interactor.register(TestData.validForm))
    }

    @Test
    fun loginTrimsEmailButNotPassword() = runTest {
        interactor.register(TestData.validForm)

        assertEquals(LoginResultDomainModel.WrongCredentials, interactor.logIn("sanani@test.com", " pass1234"))
        assertFalse(repository.sessionActive)

        assertEquals(LoginResultDomainModel.Success, interactor.logIn("  sanani@test.com ", "pass1234"))
        assertTrue(repository.sessionActive)
        assertEquals(SessionStateDomainModel.SignedIn, interactor.getSessionState())
    }

    @Test
    fun loginWithoutAccountIsWrongCredentials() = runTest {
        assertEquals(LoginResultDomainModel.WrongCredentials, interactor.logIn("sanani@test.com", "pass1234"))
    }

    @Test
    fun loginValidatesInputFirst() = runTest {
        assertTrue(interactor.logIn("sanani", "") is LoginResultDomainModel.Invalid)
    }
}
