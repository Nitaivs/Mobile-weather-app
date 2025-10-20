package com.example.weatherapp.composables

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.weatherapp.viewmodel.CurrentWeatherViewModel
import com.example.weatherapp.viewmodel.ForecastViewModel
import com.example.weatherapp.viewmodel.LocationViewModel
import com.example.weatherapp.viewmodel.SettingsViewModel

/**
 * A composable function that handles navigation within the Weather App.
 * Sets up a NavHost for navigating between different screens:
 * - Main Menu
 * - Current Weather
 * - Weather Details
 * - 7-Day Forecast
 * - Settings
 *
 * @param modifier Modifier to customize the appearance of the composable.
 */
@Composable
fun WeatherAppNavHost(
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val locationViewModel: LocationViewModel = viewModel()
    val settingsViewModel: SettingsViewModel = viewModel()
    val currentWeatherViewModel: CurrentWeatherViewModel = viewModel()
    val forecastViewModel: ForecastViewModel = viewModel()
    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "mainMenu",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable("mainMenu") {
                MainMenu(
                    modifier = modifier.padding(16.dp),
                    navController = navController,
                )
            }

            composable("currentWeather") {
                CurrentWeatherScreen(
                    modifier = Modifier.padding(16.dp),
                    locationViewModel = locationViewModel,
                    currentWeatherViewModel = currentWeatherViewModel,
                    settingsViewModel = settingsViewModel
                )
            }

            composable("weatherDetails/{date}") { backStackEntry ->
                val date = backStackEntry.arguments?.getString("date")
                WeatherDetailsScreen(
                    modifier = Modifier.padding(16.dp),
                    date.toString(),
                    forecastViewModel = forecastViewModel
                )
            }

            composable("sevenDayForecast") {
                SevenDayForecast(
                    modifier = Modifier.padding(16.dp),
                    navController = navController,
                    forecastViewModel = forecastViewModel,
                    settingsViewModel = settingsViewModel
                )
            }

            composable("settings") {
                SettingsScreen(
                    modifier = Modifier.padding(16.dp),
                    settingsViewModel = settingsViewModel
                )
            }
        }
    }
}
