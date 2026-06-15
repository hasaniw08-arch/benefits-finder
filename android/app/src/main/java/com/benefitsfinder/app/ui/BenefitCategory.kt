package com.benefitsfinder.app.ui

enum class BenefitCategory(val label: String, val shortLabel: String, val apiValue: String) {
    BENEFITS("Benefits", "Benefits", "benefits"),
    PAY("Pay", "Pay", "pay"),
    COMPENSATION("Compensation", "Comp.", "compensation"),
    MEDICAL("Medical", "Medical", "medical");

    companion object {
        fun fromApiValue(value: String): BenefitCategory {
            return entries.firstOrNull { it.apiValue == value } ?: BENEFITS
        }
    }
}
