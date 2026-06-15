package com.benefitsfinder.app.data

import com.benefitsfinder.app.data.model.BenefitsResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface BenefitsApi {
    @GET("v1/benefits")
    suspend fun getBenefits(
        @Query("zip") zip: String,
        @Query("category") category: String,
        @Query("veteran") veteran: Boolean,
        @Query("disabled") disabled: Boolean,
        @Query("low_income") lowIncome: Boolean,
        @Query("unemployed") unemployed: Boolean,
    ): BenefitsResponse
}
