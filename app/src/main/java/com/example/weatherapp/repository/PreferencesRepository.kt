package com.example.weatherapp.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.Flow


/**
 * Repository for managing user preferences such as unit type (metric/imperial) and theme (dark/light mode).
 * Provides methods to read and toggle these preferences.
 * Uses DataStore for reading and writing preferences to the device.
 * @param context The application context.
 */
class PreferencesRepository(context: Context) {
    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
        name = "settings"
    )
    private val dataStore = context.dataStore

    private val IS_METRIC = booleanPreferencesKey("is_metric")
    private val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")

    /**
     * Retrieves the current unit type preference (metric or imperial).
     * @return A Flow that contains the current unit type preference.
     */
    fun getIsMetric(): Flow<Boolean> {
        return dataStore.data.map { settings ->
            settings[IS_METRIC] ?: true // Default to true (metric) if not set
        }
    }

    /**
     * Retrieves the current theme preference (dark mode or light mode).
     * @return A Flow that contains the current theme preference.
     */
    fun getIsDarkMode(): Flow<Boolean> {
        return dataStore.data.map { settings ->
            settings[IS_DARK_MODE] ?: false // Default to false (light mode) if not set
        }
    }

    /**
     * Toggles the unit type preference between metric and imperial.
     * If the current value is true (metric), it sets it to false (imperial) and vice versa.
     */
    suspend fun toggleMetric() {
        dataStore.edit { settings ->
            val currentValue = settings[IS_METRIC] ?: true // Default to true (metric) if not set
            settings[IS_METRIC] = !currentValue
        }
    }

    /**
     * Toggles the theme preference between dark mode and light mode.
     * If the current value is true (dark mode), it sets it to false (light mode) and vice versa.
     */
    suspend fun toggleDarkMode() {
        dataStore.edit { settings ->
            val currentValue =
                settings[IS_DARK_MODE] ?: false // Default to false (light mode) if not set
            settings[IS_DARK_MODE] = !currentValue
        }
    }
}
