package com.benefitsfinder.app.data

import com.benefitsfinder.app.data.model.BenefitsResponse
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BenefitsRepository @Inject constructor(
    private val api: BenefitsApi,
) {
    suspend fun fetchBenefits(
        zip: String,
        category: String,
        veteran: Boolean,
        disabled: Boolean,
        lowIncome: Boolean,
        unemployed: Boolean,
    ): BenefitsResponse {
        return api.getBenefits(
            zip = zip,
            category = category,
            veteran = veteran,
            disabled = disabled,
            lowIncome = lowIncome,
            unemployed = unemployed,
        )
    }
}
