package com.astrology.analiz.domain.model

data class NameAnalysis(
    val analysis: String,
)

data class BirthdateAnalysis(
    val summary: String,
    val highlights: List<String>,
)

data class Transit(
    val date: String,
    val theme: String,
    val description: String,
)

data class BirthdatePremiumAnalysis(
    val report: String,
    val transits: List<Transit>,
)
