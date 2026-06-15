package com.benefitsfinder.app.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TagLabelsTest {

    @Test
    fun formatBenefitTag_mapsKnownTags() {
        assertEquals("Veteran", formatBenefitTag("veteran"))
        assertEquals("Low income", formatBenefitTag("low_income"))
    }

    @Test
    fun isFilterableBenefitTag_onlyAllowsKnownFilters() {
        assertTrue(isFilterableBenefitTag("veteran"))
        assertFalse(isFilterableBenefitTag("custom_tag"))
    }

    @Test
    fun activeTagsFromFilters_reflectsEnabledFilters() {
        val tags = activeTagsFromFilters(
            veteran = true,
            disabled = false,
            lowIncome = true,
            unemployed = false,
        )
        assertEquals(setOf("veteran", "low_income"), tags)
    }
}
