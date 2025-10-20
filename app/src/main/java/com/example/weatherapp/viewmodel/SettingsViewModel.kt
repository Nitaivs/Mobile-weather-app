package com.example.weatherapp.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.repository.PreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * ViewModel for managing settings.
 * Contains methods for interacting with PreferencesRepository to get a setting's state and toggle a setting.
 *
 * @param application The application context.
 * @property preferencesRepository An instance of PreferencesRepository for accessing user preferences.
 * @property isMetric LiveData to observe the unit type preference (metric or imperial).
 * @property isDarkMode LiveData to observe the theme preference (dark mode or light mode).
 */
class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val preferencesRepository = PreferencesRepository(application)
    val isMetric = preferencesRepository.getIsMetric().asLiveData(Dispatchers.IO)
    val isDarkMode = preferencesRepository.getIsDarkMode().asLiveData(Dispatchers.IO)

    /**
     * Retrieves the current unit type preference (metric or imperial).
     * True indicates metric, false indicates imperial units.
     * @return A Boolean indicating whether the metric system is used.
     */
    suspend fun getIsMetric(): Boolean {
        return preferencesRepository.getIsMetric().first()
    }

    /**
     * Retrieves the current theme preference (dark mode or light mode).
     * True indicates dark mode, false indicates light mode.
     * @return A Boolean indicating whether dark mode is enabled.
     */
    suspend fun getIsDarkMode(): Boolean {
        return preferencesRepository.getIsDarkMode().first()
    }

    /**
     * Toggles the unit type preference between metric and imperial.
     * If the current value is true (metric), it sets it to false (imperial) and vice versa.
     */
    fun toggleMetricSetting() {
        viewModelScope.launch {
            preferencesRepository.toggleMetric()
        }
    }

    /**
     * Toggles the theme preference between dark mode and light mode.
     * If the current value is true (dark mode), it sets it to false (light mode) and vice versa.
     */
    fun toggleDarkModeSetting() {
        viewModelScope.launch {
            preferencesRepository.toggleDarkMode()
        }
    }
}
