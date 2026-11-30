package com.example.comtanruimingweatherlab

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

internal val Context.settingsDataStore by preferencesDataStore(name = "weather_lab_settings")

private val showExplanationsKey = booleanPreferencesKey("show_answer_explanations")

internal class SettingsRepository(private val dataStore: DataStore<Preferences>) {
    val showExplanations: Flow<Boolean> = dataStore.data
        .catch { error ->
            if (error !is IOException) throw error
            emit(emptyPreferences())
        }
        .map { preferences -> preferences[showExplanationsKey] ?: true }

    suspend fun setShowExplanations(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[showExplanationsKey] = enabled
        }
    }
}
