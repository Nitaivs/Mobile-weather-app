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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.weatherapp.model.ForecastItem
import com.example.weatherapp.viewmodel.ForecastViewModel
import com.google.android.gms.maps.model.LatLng
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.livedata.observeAsState
import com.example.weatherapp.viewmodel.SettingsViewModel

/**
 * A composable that displays a weather forecast for the next seven days.
 * Allows users to fetch the forecast by city name or by selecting a location on a map.
 * @param modifier Modifier to customize the appearance of the composable.
 * @param navController A NavController that is passed to the ForecastCard composable for navigation.
 * @param forecastViewModel The ViewModel that manages the forecast data and fetching logic.
 * @param settingsViewModel The ViewModel that manages the settings state.
 */
@Composable
fun SevenDayForecast(
    modifier: Modifier = Modifier,
    navController: NavController,
    forecastViewModel: ForecastViewModel,
    settingsViewModel: SettingsViewModel
) {
    val forecastList: List<ForecastItem> = forecastViewModel.forecastList
    var city by remember { mutableStateOf("") }
    var showMap by remember { mutableStateOf(false) }
    var clickedCoordinates by remember { mutableStateOf(LatLng(0.0, 0.0)) }
    var fetchInProgress = forecastViewModel.fetchInProgress
    val errorMessage = forecastViewModel.errorMessage
    val placeName = forecastViewModel.placeName
    val context = LocalContext.current
    val isMetric = settingsViewModel.isMetric.observeAsState()

    /**
     * Handles displaying error messages related to fetching forecast data.
     * Displays a toast message when errorMessage changes and is not blank.
     *
     * @param errorMessage The error message to be displayed.
    */
    LaunchedEffect(errorMessage) {
        if (errorMessage.isNotBlank()) {
            Log.e("SevenDayForecast", "Error fetching forecast: $errorMessage")
            Toast.makeText(context, "Error fetching forecast: $errorMessage", Toast.LENGTH_LONG)
                .show()
        }
    }

    /**
     * Handler for fetching the forecast based on the coordinates clicked on the map.
     * Checks if the coordinates are valid and begins fetching the forecast.
     * Displays a toast message if the coordinates are not set, or if an error occurs.
     */
    fun mapFetchOnClickHandler() {
        try {
            Log.d(
                "MapScreen",
                "Fetching forecast for coordinates: $clickedCoordinates"
            )
            if (clickedCoordinates == LatLng(0.0, 0.0)) {
                Log.d("SevenDayForecast", "Coordinates are empty")
                Toast.makeText(
                    context,
                    "Please select a location on the map",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }
            forecastViewModel.getForecastByCoordinates(
                clickedCoordinates.latitude,
                clickedCoordinates.longitude,
                unitTypes = if (isMetric.value == true) "metric" else "imperial"
            )
            showMap = !showMap
        } catch (e: Exception) {
            Log.e("SevenDayForecast", "Error fetching forecast: ${e.message}")
            Toast.makeText(
                context,
                "Error fetching forecast",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    /**
     * Handler for fetching the forecast based on the city name entered by the user.
     * Checks if the city name is empty and if not, begins fetching the forecast.
     * Displays a toast message if the city name is empty, or if an error occurs.
     */
    fun cityFetchOnClickHandler() {
        if (city.isEmpty()) {
            Log.d("SevenDayForecast", "City name is empty")
            Toast.makeText(
                context,
                "Please enter a city name",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        try {
            forecastViewModel.getForecastForCity(
                city,
                unitTypes = if (isMetric.value == true) "metric" else "imperial"
            )
        } catch (e: Exception) {
            Log.e("SevenDayForecast", "Error fetching forecast: ${e.message}")
            Toast.makeText(
                context,
                "Error fetching forecast",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    if (showMap) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    modifier = Modifier,
                    onClick = {
                        showMap = !showMap
                    }
                ) {
                    Text("Hide Map")
                }

                Button(
                    modifier = Modifier,
                    onClick = {
                        mapFetchOnClickHandler()
                    }
                ) {
                    Text("Get Forecast")
                }
            }
            MapScreen(
                Modifier
                    .weight(1f)
                    .fillMaxSize(), onClick = { latLng ->
                    Log.d("CurrentWeatherScreen.MapScreen", "Map clicked at: $latLng")
                    clickedCoordinates = latLng
                })
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            TextField(
                value = city,
                onValueChange = { city = it },
                label = { Text("Enter city name") },
                modifier = modifier.padding(bottom = 8.dp)
            )

            Row(
                modifier = modifier,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        showMap = !showMap
                    }
                ) {
                    Text(
                        text = if (showMap) "Hide Map" else "Show Map"
                    )
                }

                Button(
                    onClick = {
                        cityFetchOnClickHandler()
                    }
                ) {
                    Text("Get Forecast")
                }
            }


            if (fetchInProgress) {
                Box(
                    modifier = modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

            } else if (forecastList.isEmpty()) {
                Column(
                    modifier = modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "No forecast data available",
                    )
                }
            } else {
                Column(
                    modifier = modifier
                        .fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "7-Day Forecast for $placeName",
                    )
                    LazyColumn(
                        modifier = modifier
                            .fillMaxWidth()
                            .weight(1f, fill = true),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        items(forecastList) { item ->
                            Log.d("SevenDayForecast", "Forecast item: $item")
                            ForecastCard(
                                modifier = Modifier.fillMaxWidth(),
                                navController = navController,
                                date = item.date,
                                weatherCode = item.weatherCode
                            )
                        }
                    }
                }
            }
        }
    }
}
