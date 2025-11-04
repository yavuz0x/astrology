package com.astrology.analiz.data.repository

import com.astrology.analiz.data.remote.AstroApi
import com.astrology.analiz.data.remote.model.BirthdatePremiumRequestDto
import com.astrology.analiz.data.remote.model.BirthdateRequestDto
import com.astrology.analiz.data.remote.model.NameRequestDto
import com.astrology.analiz.domain.model.BirthdateAnalysis
import com.astrology.analiz.domain.model.BirthdatePremiumAnalysis
import com.astrology.analiz.domain.model.NameAnalysis
import com.astrology.analiz.domain.model.Transit
import javax.inject.Inject

class AstroRepository @Inject constructor(
    private val api: AstroApi,
) {
    suspend fun analyzeName(fullname: String, userId: String? = null): Result<NameAnalysis> =
        runCatching {
            val response = api.analyzeName(NameRequestDto(fullname = fullname, userId = userId))
            NameAnalysis(analysis = response.analysis)
        }

    suspend fun analyzeBirthdate(
        birthdate: String,
        userId: String? = null,
    ): Result<BirthdateAnalysis> =
        runCatching {
            val response = api.analyzeBirthdate(
                BirthdateRequestDto(birthdate = birthdate, userId = userId),
            )
            BirthdateAnalysis(
                summary = response.summary,
                highlights = response.highlights,
            )
        }

    suspend fun analyzeBirthdatePremium(
        birthdate: String,
        userId: String? = null,
        range: String = "monthly",
    ): Result<BirthdatePremiumAnalysis> =
        runCatching {
            val response = api.analyzeBirthdatePremium(
                BirthdatePremiumRequestDto(
                    birthdate = birthdate,
                    userId = userId,
                    range = range,
                ),
            )
            BirthdatePremiumAnalysis(
                report = response.report,
                transits = response.transits.map {
                    Transit(
                        date = it.date,
                        theme = it.theme,
                        description = it.description,
                    )
                },
            )
        }
}
