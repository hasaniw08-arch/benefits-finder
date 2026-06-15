package com.benefitsfinder.app.ui

import com.benefitsfinder.app.ui.components.EligibilityFilterState

fun EligibilityFilterState.activeTags(): Set<String> = buildSet {
    if (veteran) add("veteran")
    if (disabled) add("disabled")
    if (lowIncome) add("low_income")
    if (unemployed) add("unemployed")
}

fun activeTagsFromFilters(
    veteran: Boolean,
    disabled: Boolean,
    lowIncome: Boolean,
    unemployed: Boolean,
): Set<String> = EligibilityFilterState(
    veteran = veteran,
    disabled = disabled,
    lowIncome = lowIncome,
    unemployed = unemployed,
).activeTags()
