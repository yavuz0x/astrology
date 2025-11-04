package com.astrology.analiz.ui.subscription

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.astrology.analiz.data.repository.SubscriptionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SubscriptionViewModel @Inject constructor(
    private val repository: SubscriptionRepository,
) : ViewModel() {

    val isSubscribed: StateFlow<Boolean> = repository.subscriptionStatus
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    fun setSubscribed(value: Boolean) {
        viewModelScope.launch {
            repository.setSubscribed(value)
        }
    }
}
