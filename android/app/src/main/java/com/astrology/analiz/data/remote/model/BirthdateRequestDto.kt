package com.astrology.analiz.data.remote.model

import com.squareup.moshi.Json

data class BirthdateRequestDto(
    @Json(name = "birthdate") val birthdate: String,
    @Json(name = "userId") val userId: String? = null,
)

data class BirthdateResponseDto(
    @Json(name = "status") val status: String,
    @Json(name = "summary") val summary: String,
    @Json(name = "highlights") val highlights: List<String>,
)

data class BirthdatePremiumRequestDto(
    @Json(name = "birthdate") val birthdate: String,
    @Json(name = "userId") val userId: String? = null,
    @Json(name = "range") val range: String = "monthly",
)

data class TransitItemDto(
    @Json(name = "date") val date: String,
    @Json(name = "theme") val theme: String,
    @Json(name = "description") val description: String,
)

data class BirthdatePremiumResponseDto(
    @Json(name = "status") val status: String,
    @Json(name = "report") val report: String,
    @Json(name = "transits") val transits: List<TransitItemDto>,
)
