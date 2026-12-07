package com.example.ternakku

import com.example.ternakku.util.ValidationUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidationUtilsTest {

    @Test
    fun validateUsername_validAndInvalidCases() {
        assertNull(ValidationUtils.validateUsername("ilham0118"))
        assertNotNull(ValidationUtils.validateUsername(""))
        assertNotNull(ValidationUtils.validateUsername("ab"))
        assertNotNull(ValidationUtils.validateUsername("ilham saputra"))
    }

    @Test
    fun validateEmail_validAndInvalidCases() {
        assertNull(ValidationUtils.validateEmail("ilham@ternakku.com"))
        assertNotNull(ValidationUtils.validateEmail(""))
        assertNotNull(ValidationUtils.validateEmail("ilham.ternakku.com"))
    }

    @Test
    fun validatePassword_validAndInvalidCases() {
        assertNull(ValidationUtils.validatePassword("password123"))
        assertNotNull(ValidationUtils.validatePassword(""))
        assertNotNull(ValidationUtils.validatePassword("1234567"))
    }

    @Test
    fun validateHarga_validAndInvalidCases() {
        assertNull(ValidationUtils.validateHarga("25000000"))
        assertNotNull(ValidationUtils.validateHarga(""))
        assertNotNull(ValidationUtils.validateHarga("abc"))
        assertNotNull(ValidationUtils.validateHarga("0"))
        assertNotNull(ValidationUtils.validateHarga("-5000"))
        assertEquals("Nominal harga terlalu besar", ValidationUtils.validateHarga("9999999999"))
    }

    @Test
    fun isValidIsoDate_checksStrictFormatAndCalendar() {
        assertTrue(ValidationUtils.isValidIsoDate("2025-02-28"))
        assertFalse(ValidationUtils.isValidIsoDate("2025-02-30"))
        assertFalse(ValidationUtils.isValidIsoDate("28-02-2025"))
        assertFalse(ValidationUtils.isValidIsoDate(""))
    }

    @Test
    fun formatRupiah_formatsIndonesianThousandsSeparator() {
        assertEquals("Rp 25.000.000", ValidationUtils.formatRupiah(25000000))
    }
}
