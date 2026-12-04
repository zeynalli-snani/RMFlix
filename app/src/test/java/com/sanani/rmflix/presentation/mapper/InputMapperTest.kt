package com.sanani.rmflix.presentation.mapper

import com.sanani.rmflix.R
import com.sanani.rmflix.exception.ProfilePhotoException
import org.junit.Assert.assertEquals
import org.junit.Test

class InputMapperTest {

    @Test
    fun searchQueryIsCappedAndKeepsOneLine() {
        assertEquals(MAX_QUERY_LENGTH, "r".repeat(200).toQueryInput().length)
        assertEquals("rick morty", "rick\r\n morty".toQueryInput())
    }

    @Test
    fun ageAcceptsOnlyThreeDigits() {
        assertEquals("22", "2a2".toAgeInput())
        assertEquals("123", "12345".toAgeInput())
        assertEquals("3", "-3".toAgeInput())
    }

    @Test
    fun textFieldsAreCapped() {
        assertEquals(MAX_NAME_LENGTH, "a".repeat(500).toNameInput().length)
        assertEquals(MAX_EMAIL_LENGTH, "a".repeat(500).toEmailInput().length)
        assertEquals(MAX_PASSWORD_LENGTH, "a".repeat(500).toPasswordInput().length)
        assertEquals("pass 1234", "pass 1234\n".toPasswordInput())
    }

    @Test
    fun photoErrorsHaveTheirOwnMessages() {
        assertEquals(R.string.error_photo_unsupported, ProfilePhotoException.UnsupportedFormat().toPhotoErrorRes())
        assertEquals(R.string.error_photo_too_large, ProfilePhotoException.TooLarge().toPhotoErrorRes())
        assertEquals(R.string.error_photo_save_failed, IllegalStateException().toPhotoErrorRes())
    }
}
