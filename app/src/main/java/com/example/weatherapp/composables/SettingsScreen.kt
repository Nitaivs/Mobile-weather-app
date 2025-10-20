package com.example.weatherapp.composables

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.weatherapp.viewmodel.SettingsViewModel

/**
 * A composable that displays the settings screen of the weather app.
 * Allows users to toggle units between Metric and Imperial, and toggle the theme between dark mode and light mode.
 * @param modifier Modifier to customize the appearance of the composable.
 * @param settingsViewModel The ViewModel that manages the settings state.
 */
@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,
    settingsViewModel: SettingsViewModel
) {
    // Observe the settings from the ViewModel
    val isMetric = settingsViewModel.isMetric.observeAsState(initial = true)
    val isDarkMode = settingsViewModel.isDarkMode.observeAsState(initial = false)

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Current units: ${if (isMetric.value) "Metric" else "Imperial"}",
                modifier = Modifier.padding(8.dp),
            )
            Text(
                text = "Unit changes will take effect on next weather data fetch",
                modifier = Modifier,
            )
            Button(
                modifier = modifier,
                onClick = {
                    settingsViewModel.toggleMetricSetting()
                }
            ) {
                Text(text = "Toggle Units")
            }

            Text(
                text = "Current theme: ${if (isDarkMode.value) "Dark Mode" else "Light Mode"}",
                modifier = modifier,
            )

            Button(
                modifier = modifier,
                onClick = {
                    settingsViewModel.toggleDarkModeSetting()
                }
            ) {
                Text(text = "Toggle Theme")
            }
        }

    }
}
