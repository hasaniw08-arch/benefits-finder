package com.benefitsfinder.app.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ServiceLink(
    val label: String,
    val url: String,
)

@JsonClass(generateAdapter = true)
data class BenefitProgram(
    val id: String,
    val title: String,
    val category: String,
    val tags: List<String>,
    val levels: List<String>,
    val states: List<String>,
    val summary: String,
    val links: List<ServiceLink>,
)

@JsonClass(generateAdapter = true)
data class LocationResponse(
    val zip: String,
    val state: String,
    val state_name: String,
    val county: String,
    val county_fips: String? = null,
    val source: String = "zipcodes",
)

@JsonClass(generateAdapter = true)
data class FacilitySummary(
    val id: String,
    val name: String,
    val facility_type: String,
    val address: String,
    val phone: String? = null,
    val distance_miles: Double? = null,
    val url: String? = null,
)

@JsonClass(generateAdapter = true)
data class BenefitsResponse(
    val zip: String,
    val category: String,
    val location: LocationResponse,
    val active_tags: List<String>,
    val programs: List<BenefitProgram>,
    val service_links: List<ServiceLink>,
    val facilities: List<FacilitySummary> = emptyList(),
    val location_warning: String? = null,
    val disclaimer: String,
)
