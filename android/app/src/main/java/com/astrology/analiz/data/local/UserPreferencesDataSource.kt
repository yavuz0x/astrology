package com.astrology.analiz.data.local

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "astrology_preferences")

@Singleton
class UserPreferencesDataSource @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    companion object {
        private val KEY_IS_SUBSCRIBED = booleanPreferencesKey("is_subscribed")
    }

    val subscriptionFlow: Flow<Boolean> = context.dataStore.data
        .map { preferences -> preferences[KEY_IS_SUBSCRIBED] ?: false }

    suspend fun setSubscribed(value: Boolean) {
        context.dataStore.edit { prefs: Preferences ->
            prefs[KEY_IS_SUBSCRIBED] = value
        }
    }
}
