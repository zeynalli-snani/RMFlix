package com.sanani.rmflix.domain.rule

import com.sanani.rmflix.domain.model.AccountFieldDomainModel
import com.sanani.rmflix.domain.model.ValidationErrorDomainModel
import com.sanani.rmflix.fake.TestData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountValidatorTest {

    private val validator = AccountValidator()

    @Test
    fun validFormHasNoErrorsAndIsTrimmed() {
        val form = TestData.validForm.copy(name = "  Sanani ", email = " sanani@test.com ")

        assertTrue(validator.validateRegistration(form).isEmpty())
        val account = validator.toAccount(form)!!
        assertEquals("Sanani", account.name)
        assertEquals("sanani@test.com", account.email)
        assertEquals(22, account.age)
    }

    @Test
    fun everyInvalidFieldGetsItsOwnError() {
        val form = TestData.validForm.copy(name = "   ", surname = "", age = "abc", email = "sanani@", password = "pass")

        val errors = validator.validateRegistration(form)

        assertEquals(ValidationErrorDomainModel.NameRequired, errors[AccountFieldDomainModel.Name])
        assertEquals(ValidationErrorDomainModel.SurnameRequired, errors[AccountFieldDomainModel.Surname])
        assertEquals(ValidationErrorDomainModel.InvalidAge, errors[AccountFieldDomainModel.Age])
        assertEquals(ValidationErrorDomainModel.InvalidEmail, errors[AccountFieldDomainModel.Email])
        assertEquals(ValidationErrorDomainModel.PasswordTooShort, errors[AccountFieldDomainModel.Password])
        assertNull(validator.toAccount(form))
    }

    @Test
    fun ageMustBeAPositiveWholeNumber() {
        listOf("0", "-1", "2.5", "").forEach { age ->
            val errors = validator.validateRegistration(TestData.validForm.copy(age = age))
            assertEquals(age, ValidationErrorDomainModel.InvalidAge, errors[AccountFieldDomainModel.Age])
        }
    }

    @Test
    fun blankPasswordOfEightSpacesIsRejected() {
        val errors = validator.validateRegistration(TestData.validForm.copy(password = "        "))
        assertEquals(ValidationErrorDomainModel.PasswordTooShort, errors[AccountFieldDomainModel.Password])
    }

    @Test
    fun loginNeedsValidEmailAndAnyPassword() {
        assertTrue(validator.validateLogin(" sanani@test.com ", "x").isEmpty())

        val errors = validator.validateLogin("", "")
        assertEquals(ValidationErrorDomainModel.InvalidEmail, errors[AccountFieldDomainModel.Email])
        assertEquals(ValidationErrorDomainModel.PasswordRequired, errors[AccountFieldDomainModel.Password])
    }
}
