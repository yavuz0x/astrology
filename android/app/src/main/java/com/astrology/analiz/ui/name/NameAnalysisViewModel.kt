package com.astrology.analiz.ui.name

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.astrology.analiz.data.repository.AstroRepository
import com.astrology.analiz.domain.model.NameAnalysis
import com.astrology.analiz.ui.state.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class NameAnalysisViewModel @Inject constructor(
    private val repository: AstroRepository,
) : ViewModel() {

    private val _uiState: MutableStateFlow<UiState<NameAnalysis>> =
        MutableStateFlow(UiState.Idle)
    val uiState: StateFlow<UiState<NameAnalysis>> = _uiState.asStateFlow()

    fun submit(fullname: String, userId: String? = null) {
        if (fullname.isBlank()) {
            _uiState.value = UiState.Error("Lütfen ad ve soyad girin.")
            return
        }
        _uiState.value = UiState.Loading
        viewModelScope.launch {
            val result = repository.analyzeName(fullname, userId)
            _uiState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = {
                    UiState.Error(
                        it.localizedMessage ?: "Bir hata oluştu. Lütfen tekrar deneyin.",
                    )
                },
            )
        }
    }

    fun reset() {
        _uiState.value = UiState.Idle
    }
}
