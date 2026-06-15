package com.benefitsfinder.app.data.model

import com.squareup.moshi.Json

data class RemoteUserPreferences(
    @Json(name = "zip_code") val zipCode: String = "",
    val category: String = "benefits",
    val veteran: Boolean = false,
    val disabled: Boolean = false,
    @Json(name = "low_income") val lowIncome: Boolean = false,
    val unemployed: Boolean = false,
    @Json(name = "favorite_program_ids") val favoriteProgramIds: List<String> = emptyList(),
    @Json(name = "updated_at") val updatedAt: String? = null,
)

data class AnonymousUserResponse(
    @Json(name = "user_id") val userId: String,
)
