package com.example.weatherapp.composables

import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.weatherapp.viewmodel.CurrentWeatherViewModel
import com.example.weatherapp.viewmodel.LocationViewModel
import com.example.weatherapp.viewmodel.SettingsViewModel
import com.google.android.gms.maps.model.LatLng

/**
 * A composable function for fetching and displaying the current weather.
 * Contains functionality to fetch weather by city name, selecting a location on a map, and by using the device's current location.
 * @param modifier Modifier to customize the appearance of the composable.
 * @param locationViewModel ViewModel for managing the device's location and permissions.
 * @param currentWeatherViewModel ViewModel that contains the current weather data and fetching logic.
 * @param settingsViewModel ViewModel that manages the app's settings.
 */
@Composable
fun CurrentWeatherScreen(
    modifier: Modifier = Modifier,
    locationViewModel: LocationViewModel,
    currentWeatherViewModel: CurrentWeatherViewModel,
    settingsViewModel: SettingsViewModel
) {
    var weatherData = currentWeatherViewModel.currentWeather
    var isLoading = currentWeatherViewModel.fetchInProgress
    var showMap by remember { mutableStateOf(false) }
    var clickedCoordinates by remember { mutableStateOf(LatLng(0.0, 0.0)) }
    var city by remember { mutableStateOf("") }
    val locationPermission = locationViewModel.checkLocationPermission()
    val context = LocalContext.current
    val placeName = currentWeatherViewModel.placeName
    val errorMessage = currentWeatherViewModel.errorMessage
    val isMetric = settingsViewModel.isMetric.observeAsState()

    /**
     * Handles displaying error messages related to fetching weather data.
     * Displays a toast message when errorMessage changes and is not blank.
     *
     * @param errorMessage The error message to display.
     */
    LaunchedEffect(errorMessage) {
        if (errorMessage.isNotBlank()) {
            Log.e("CurrentWeatherScreen.LaunchedEffect", "Error fetching weather: $errorMessage")
            Toast.makeText(context, "Error fetching weather: $errorMessage", Toast.LENGTH_LONG)
                .show()
        }
    }

    /**
     * Handler for fetching weather based on clicked coordinates on the map.
     * Checks if coordinates are valid, starts fetching weather data, and closes the map view.
     * Shows a toast message if coordinates are not selected or if an error occurs.
     */
    fun mapFetchOnClickHandler() {
        try {
            Log.d(
                "CurrentWeatherScreen",
                "Fetching weather for coordinates: $clickedCoordinates"
            )

            if (clickedCoordinates == LatLng(0.0, 0.0)) {
                Log.d("CurrentWeatherScreen", "Coordinates are empty")
                Toast.makeText(
                    context,
                    "Please select a location on the map",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            Log.d(
                "CurrentWeatherScreen",
                "isMetric value: ${isMetric.value}"
            )
            Log.d("CurrentWeatherScreen", "Using metric units for weather data")
            currentWeatherViewModel.fetchCurrentWeatherByCoordinates(
                latitude = clickedCoordinates.latitude,
                longitude = clickedCoordinates.longitude,
                unitTypes = if (isMetric.value == true) "metric" else "imperial"
            )

            Log.d(
                "CurrentWeatherScreen",
                "Weather data fetched for coordinates: $clickedCoordinates"
            )
            // Reset clicked coordinates after fetching
            clickedCoordinates = LatLng(0.0, 0.0)
            showMap = !showMap
        } catch (e: Exception) {
            Log.e(
                "CurrentWeatherScreen",
                "Error fetching weather by coordinates: ${e.message}"
            )
            Toast.makeText(
                context,
                "Error encountered while fetching weather",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    /**
     * Handler for fetching weather based on the city name entered by the user.
     * Validates the city name and starts fetching weather data.
     * Shows a toast message if the city name is blank or if an error occurs.
     */
    fun cityFetchOnClickHandler() {
        if (city.isBlank()) {
            Log.d(
                "CurrentWeatherScreen.cityFetchOnClickHandler",
                "City name is blank, showing toast"
            )
            Toast.makeText(
                context,
                "Please enter a city name",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        Log.d(
            "CurrentWeatherScreen.cityFetchOnClickHandler",
            "Fetching current weather for city: $city"
        )

        try {
            Log.d(
                "CurrentWeatherScreen.cityFetchOnClickHandler",
                "isMetric value: ${isMetric.value}"
            )
            Log.d(
                "CurrentWeatherScreen.cityFetchOnClickHandler",
                "Using metric units for city weather data"
            )
            currentWeatherViewModel.fetchCurrentWeatherForCity(
                city = city,
                unitTypes = if (isMetric.value == true) "metric" else "imperial"
            )
        } catch (e: Exception) {
            Log.e(
                "CurrentWeatherScreen.cityFetchOnClickHandler",
                "Error fetching current weather for city: ${e.message}"
            )
            Toast.makeText(
                context,
                "Error encountered while fetching weather for city",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    /**
     * Fetches the current local weather based on the device's location.
     * Checks if location permission is granted before fetching.
     * Shows a toast message if permission is not granted, or if an error occurs.
     */
    fun fetchLocalWeather() {
        try {
            if (!locationPermission) {
                Log.d("CurrentWeatherScreen", "Location permission not granted")
                Toast.makeText(
                    context,
                    "Please enable location permission to fetch local weather",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }
            Log.d("CurrentWeatherScreen", "Location permission granted")
            currentWeatherViewModel.fetchCurrentLocalWeather(
                locationViewModel,
                unitTypes = if (isMetric.value == true) "metric" else "imperial"
            )
        } catch (e: Exception) {
            Log.e("CurrentWeatherScreen", "Error fetching local weather: ${e.message}")
            Toast.makeText(
                context,
                "Error encountered while fetching local weather",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    if (showMap) {
        Column {
            Row(
                modifier = modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        showMap = !showMap
                    }
                ) {
                    Text("Hide Map")
                }

                Button(
                    onClick = {
                        mapFetchOnClickHandler()
                    }
                ) {
                    Text("Get Weather")
                }
            }
            MapScreen(
                modifier
                    .weight(1f)
                    .fillMaxSize(), onClick = { latLng ->
                    Log.d("CurrentWeatherScreen.MapScreen", "Map clicked at: $latLng")
                    clickedCoordinates = latLng
                })
        }
    } else if (isLoading) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            TextField(
                value = city,
                onValueChange = { city = it },
                label = { Text("Enter city name") },
                modifier = modifier.padding(2.dp)
            )

            Row(
                modifier = modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        showMap = !showMap
                    }
                ) {
                    Text(text = "Show Map")
                }

                Button(
                    onClick = {
                        cityFetchOnClickHandler()
                    }
                ) {
                    Text("Get Weather")
                }

            }
            Button(
                onClick = {
                    fetchLocalWeather()
                }
            ) {
                Text(text = "Fetch Local Weather")
            }

            if (weatherData == null) {
                Box(
                    modifier = modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        modifier = modifier,
                        text = """
                        No weather data available.
                        Press "Fetch Local Weather" to get the current weather for your location,
                        enter a city name and press "Get Weather" or select a location on the map and press "Get Weather".
                        """.trimIndent()
                    )
                }
            } else {
                Text(
                    modifier = modifier,
                    text = "Current Weather in $placeName",
                )

                WeatherIcon(
                    modifier = modifier,
                    weatherCode = weatherData?.currentValues?.weatherCode,
                )

                Text(
                    modifier = modifier,
                    text = """
                    Temperature: ${weatherData?.currentValues?.temperature} ${weatherData?.currentUnits?.temperature}
                    Wind Speed: ${weatherData?.currentValues?.windSpeed} ${weatherData?.currentUnits?.windSpeed}
                    Humidity: ${weatherData?.currentValues?.humidity} ${weatherData?.currentUnits?.humidity}
                    """.trimIndent()
                )
            }
        }
    }
}

