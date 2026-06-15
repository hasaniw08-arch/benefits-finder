package com.benefitsfinder.app.ui

fun formatBenefitTag(tag: String): String = when (tag) {
    "veteran" -> "Veteran"
    "disabled" -> "Disabled"
    "low_income" -> "Low income"
    "unemployed" -> "Unemployed"
    else -> tag.replace('_', ' ').replaceFirstChar { char -> char.uppercase() }
}

fun isFilterableBenefitTag(tag: String): Boolean = tag in FILTERABLE_BENEFIT_TAGS

private val FILTERABLE_BENEFIT_TAGS = setOf("veteran", "disabled", "low_income", "unemployed")
