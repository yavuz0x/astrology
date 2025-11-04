package com.astrology.analiz.data.remote.model

import com.squareup.moshi.Json

data class NameRequestDto(
    @Json(name = "fullname") val fullname: String,
    @Json(name = "userId") val userId: String? = null,
    @Json(name = "locale") val locale: String = "tr",
)

data class NameResponseDto(
    @Json(name = "status") val status: String,
    @Json(name = "analysis") val analysis: String,
)
