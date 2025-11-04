package com.astrology.analiz.data.repository

import com.astrology.analiz.data.local.UserPreferencesDataSource
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow

@Singleton
class SubscriptionRepository @Inject constructor(
    private val userPreferencesDataSource: UserPreferencesDataSource,
) {
    val subscriptionStatus: Flow<Boolean> = userPreferencesDataSource.subscriptionFlow

    suspend fun setSubscribed(isSubscribed: Boolean) {
        userPreferencesDataSource.setSubscribed(isSubscribed)
    }
}
