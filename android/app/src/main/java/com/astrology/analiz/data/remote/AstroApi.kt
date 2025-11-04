package com.astrology.analiz.data.remote

import com.astrology.analiz.data.remote.model.BirthdatePremiumRequestDto
import com.astrology.analiz.data.remote.model.BirthdatePremiumResponseDto
import com.astrology.analiz.data.remote.model.BirthdateRequestDto
import com.astrology.analiz.data.remote.model.BirthdateResponseDto
import com.astrology.analiz.data.remote.model.NameRequestDto
import com.astrology.analiz.data.remote.model.NameResponseDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AstroApi {
    @POST("/api/analyze/name")
    suspend fun analyzeName(@Body body: NameRequestDto): NameResponseDto

    @POST("/api/analyze/birthdate")
    suspend fun analyzeBirthdate(@Body body: BirthdateRequestDto): BirthdateResponseDto

    @POST("/api/analyze/birthdate/premium")
    suspend fun analyzeBirthdatePremium(@Body body: BirthdatePremiumRequestDto): BirthdatePremiumResponseDto
}
