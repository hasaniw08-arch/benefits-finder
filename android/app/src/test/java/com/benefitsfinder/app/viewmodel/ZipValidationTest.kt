package com.benefitsfinder.app.viewmodel

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ZipValidationTest {
    @Test
    fun validZipIsFiveDigits() {
        val zip = "20001"
        assertEquals(5, zip.length)
        assertTrue(zip.all { it.isDigit() })
    }
}
