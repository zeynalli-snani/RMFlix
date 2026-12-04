package com.sanani.rmflix.domain.interactor

import com.sanani.rmflix.domain.model.AccountFieldDomainModel
import com.sanani.rmflix.domain.model.CredentialsDomainModel
import com.sanani.rmflix.domain.model.LoginResultDomainModel
import com.sanani.rmflix.domain.model.RegistrationFormDomainModel
import com.sanani.rmflix.domain.model.RegistrationResultDomainModel
import com.sanani.rmflix.domain.model.SessionStateDomainModel
import com.sanani.rmflix.domain.model.ValidationErrorDomainModel
import com.sanani.rmflix.fake.FakeAccountRepository
import com.sanani.rmflix.fake.TestData
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthenticatorImplTest {

    private val repository = FakeAccountRepository()
    private val authenticator = AuthenticatorImpl(repository)

    private suspend fun registrationErrors(form: RegistrationFormDomainModel) =
        (authenticator.register(form) as RegistrationResultDomainModel.Invalid).errors

    @Test
    fun registrationSavesTrimmedAccountWithInactiveSession() = runTest {
        assertEquals(SessionStateDomainModel.NoAccount, authenticator.getSessionState())

        val result = authenticator.register(TestData.validForm.copy(name = "  Sanani ", email = " sanani@test.com "))

        assertEquals(RegistrationResultDomainModel.Success, result)
        assertEquals("Sanani", repository.account?.name)
        assertEquals("sanani@test.com", repository.account?.email)
        assertEquals(22, repository.account?.age)
        assertFalse(repository.sessionActive)
        assertEquals(SessionStateDomainModel.SignedOut, authenticator.getSessionState())
    }

    @Test
    fun everyInvalidFieldGetsItsOwnError() = runTest {
        val errors = registrationErrors(TestData.validForm.copy(name = "   ", surname = "", age = "abc", email = "sanani@", password = "pass"))

        assertEquals(ValidationErrorDomainModel.NameRequired, errors[AccountFieldDomainModel.Name])
        assertEquals(ValidationErrorDomainModel.SurnameRequired, errors[AccountFieldDomainModel.Surname])
        assertEquals(ValidationErrorDomainModel.InvalidAge, errors[AccountFieldDomainModel.Age])
        assertEquals(ValidationErrorDomainModel.InvalidEmail, errors[AccountFieldDomainModel.Email])
        assertEquals(ValidationErrorDomainModel.PasswordTooShort, errors[AccountFieldDomainModel.Password])
        assertNull(repository.account)
    }

    @Test
    fun ageMustBeAPositiveWholeNumber() = runTest {
        listOf("0", "-1", "2.5", "").forEach { age ->
            assertEquals(age, ValidationErrorDomainModel.InvalidAge, registrationErrors(TestData.validForm.copy(age = age))[AccountFieldDomainModel.Age])
        }
    }

    @Test
    fun blankPasswordOfEightSpacesIsRejected() = runTest {
        val errors = registrationErrors(TestData.validForm.copy(password = "        "))
        assertEquals(ValidationErrorDomainModel.PasswordTooShort, errors[AccountFieldDomainModel.Password])
    }

    @Test
    fun secondRegistrationIsRejected() = runTest {
        authenticator.register(TestData.validForm)
        assertEquals(RegistrationResultDomainModel.AccountAlreadyExists, authenticator.register(TestData.validForm))
    }

    @Test
    fun saveFailureIsReported() = runTest {
        repository.failWrites = true
        assertEquals(RegistrationResultDomainModel.SaveFailed, authenticator.register(TestData.validForm))
    }

    @Test
    fun loginTrimsEmailButNotPassword() = runTest {
        authenticator.register(TestData.validForm)

        assertEquals(LoginResultDomainModel.WrongCredentials, authenticator.logIn(CredentialsDomainModel("sanani@test.com", " pass1234")))
        assertFalse(repository.sessionActive)

        assertEquals(LoginResultDomainModel.Success, authenticator.logIn(CredentialsDomainModel("  sanani@test.com ", "pass1234")))
        assertTrue(repository.sessionActive)
        assertEquals(SessionStateDomainModel.SignedIn, authenticator.getSessionState())
    }

    @Test
    fun ageAboveOneHundredFiftyIsRejected() = runTest {
        assertEquals(ValidationErrorDomainModel.InvalidAge, registrationErrors(TestData.validForm.copy(age = "151"))[AccountFieldDomainModel.Age])
        assertEquals(ValidationErrorDomainModel.InvalidAge, registrationErrors(TestData.validForm.copy(age = "99999999999"))[AccountFieldDomainModel.Age])
    }

    // checking that email case does not matter but password case does
    @Test
    fun loginEmailIgnoresCaseButPasswordDoesNot() = runTest {
        authenticator.register(TestData.validForm)

        assertEquals(LoginResultDomainModel.WrongCredentials, authenticator.logIn(CredentialsDomainModel("sanani@test.com", "PASS1234")))
        assertEquals(LoginResultDomainModel.Success, authenticator.logIn(CredentialsDomainModel("Sanani@Test.com", "pass1234")))
    }

    @Test
    fun unreadableStorageCountsAsNoAccount() = runTest {
        repository.failReads = true
        assertEquals(SessionStateDomainModel.NoAccount, authenticator.getSessionState())
    }

    @Test
    fun loginWithoutAccountIsWrongCredentials() = runTest {
        assertEquals(LoginResultDomainModel.WrongCredentials, authenticator.logIn(CredentialsDomainModel("sanani@test.com", "pass1234")))
    }

    @Test
    fun loginNeedsValidEmailAndAPassword() = runTest {
        val errors = (authenticator.logIn(CredentialsDomainModel("", "")) as LoginResultDomainModel.Invalid).errors
        assertEquals(ValidationErrorDomainModel.InvalidEmail, errors[AccountFieldDomainModel.Email])
        assertEquals(ValidationErrorDomainModel.PasswordRequired, errors[AccountFieldDomainModel.Password])
    }
}
