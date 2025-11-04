package com.astrology.analiz.ui.birthdate

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.astrology.analiz.data.repository.AstroRepository
import com.astrology.analiz.domain.model.BirthdateAnalysis
import com.astrology.analiz.domain.model.BirthdatePremiumAnalysis
import com.astrology.analiz.ui.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class BirthdateViewModel @Inject constructor(
    private val repository: AstroRepository,
) : ViewModel() {

    private val _basicState = MutableStateFlow<UiState<BirthdateAnalysis>>(UiState.Idle)
    val basicState: StateFlow<UiState<BirthdateAnalysis>> = _basicState.asStateFlow()

    private val _premiumState = MutableStateFlow<UiState<BirthdatePremiumAnalysis>>(UiState.Idle)
    val premiumState: StateFlow<UiState<BirthdatePremiumAnalysis>> = _premiumState.asStateFlow()

    fun analyzeBasic(day: String, month: String, year: String, userId: String? = null) {
        val formatted = toIsoDate(day, month, year) ?: run {
            _basicState.value = UiState.Error("Geçerli bir tarih girin (GG/AA/YYYY)")
            return
        }
        _basicState.value = UiState.Loading
        viewModelScope.launch {
            val result = repository.analyzeBirthdate(formatted, userId)
            _basicState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = {
                    UiState.Error(
                        it.localizedMessage ?: "Bir hata oluştu. Lütfen tekrar deneyin.",
                    )
                },
            )
        }
    }

    fun analyzePremium(
        day: String,
        month: String,
        year: String,
        userId: String? = null,
        range: String = "monthly",
    ) {
        val formatted = toIsoDate(day, month, year) ?: run {
            _premiumState.value = UiState.Error("Geçerli bir tarih girin (GG/AA/YYYY)")
            return
        }
        _premiumState.value = UiState.Loading
        viewModelScope.launch {
            val result = repository.analyzeBirthdatePremium(formatted, userId, range)
            _premiumState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = {
                    UiState.Error(
                        it.localizedMessage ?: "Bir hata oluştu. Lütfen tekrar deneyin.",
                    )
                },
            )
        }
    }

    fun resetPremium() {
        _premiumState.value = UiState.Idle
    }

    private fun toIsoDate(day: String, month: String, year: String): String? =
        runCatching {
            val formatted = "%s-%s-%s".format(year.padStart(4, '0'), month.padStart(2, '0'), day.padStart(2, '0'))
            LocalDate.parse(formatted, DateTimeFormatter.ISO_LOCAL_DATE)
            formatted
        }.getOrNull()
}
