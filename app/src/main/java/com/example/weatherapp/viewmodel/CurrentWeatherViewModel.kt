package com.example.weatherapp.viewmodel

import android.app.Application
import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.network.CurrentWeatherResponse
import com.example.weatherapp.network.GeocodingService
import com.example.weatherapp.network.WeatherAPIService
import kotlinx.coroutines.launch
import com.example.weatherapp.util.ApiKeyProvider

/**
 * ViewModel for managing current weather data.
 * Provides methods to fetch current weather by coordinates, location of the device, or city name.
 * @param application The application context.
 *
 * @property apiKey The API key for the Google Geocoding API.
 * @property currentWeather Mutable state for storing fetched weather data.
 * @property fetchInProgress Mutable state indicating if a fetch is in progress.
 * @property placeName Mutable state for storing the name of the place associated with the fetched weather data.
 * @property errorMessage Mutable state for storing any error messages encountered during data fetching.
 */
class CurrentWeatherViewModel(application: Application) : AndroidViewModel(application) {
    private val apiKey = ApiKeyProvider.getApiKey(application)
    private var _currentWeather = mutableStateOf<CurrentWeatherResponse?>(null)
    val currentWeather: CurrentWeatherResponse?
        get() = _currentWeather.value

    private var _fetchInProgress = mutableStateOf(false)
    val fetchInProgress: Boolean
        get() = _fetchInProgress.value

    private var _placeName = mutableStateOf("")
    val placeName: String
        get() = _placeName.value

    private var _errorMessage = mutableStateOf("")
    val errorMessage: String
        get() = _errorMessage.value

    /**
     * Fetches the current weather data for the specified coordinates.
     * @param latitude The latitude of the location.
     * @param longitude The longitude of the location.
     * @param unitTypes The unit types for the weather data (default is "metric").
     */
    fun fetchCurrentWeatherByCoordinates(
        latitude: Double,
        longitude: Double,
        unitTypes: String = "metric"
    ) {
        _fetchInProgress.value = true
        _errorMessage.value = ""
        Log.d(
            "CurrentWeatherViewModel.getCurrentWeatherByCoordinates",
            "Fetching current weather for coordinates: $latitude, $longitude"
        )
        viewModelScope.launch {
            try {
                val response = if (unitTypes == "metric") {
                    WeatherAPIService.service.getCurrentWeather(
                        latitude,
                        longitude
                    )
                } else {
                    WeatherAPIService.service.getCurrentWeather(
                        latitude,
                        longitude,
                        windSpeedUnit = "mph",
                        temperatureUnit = "fahrenheit",
                        precipitationUnit = "inch"
                    )
                }

                if (response.currentValues.date.isBlank()) {
                    Log.d(
                        "CurrentWeatherViewModel.getCurrentWeatherByCoordinates",
                        "No current weather data available"
                    )
                    throw Exception("No current weather data available")
                }

                _placeName.value = GeocodingService.reverseGeocodingService.getPlaceName(
                    apiKey = apiKey.toString(),
                    latLng = "$latitude,$longitude"
                ).placeName ?: "Unknown Place"

                Log.d(
                    "CurrentWeatherViewModel.getCurrentWeatherByCoordinates",
                    "Response: $response"
                )
                _currentWeather.value = response
            } catch (e: Exception) {
                Log.e(
                    "CurrentWeatherViewModel.getCurrentWeatherByCoordinates",
                    "Error fetching current weather: ${e.message}"
                )
                _errorMessage.value = e.message.toString()
            } finally {
                _fetchInProgress.value = false
            }
        }
    }


    /**
     * Fetches the current local weather based on the last known location of the device.
     * @param locationViewModel An instance of [LocationViewModel], used to get the last known location of the device.
     * @param unitTypes The unit types for the weather data (default is "metric").
     */
    fun fetchCurrentLocalWeather(
        locationViewModel: LocationViewModel,
        unitTypes: String = "metric"
    ) {
        _fetchInProgress.value = true
        _errorMessage.value = ""
        viewModelScope.launch {
            try {
                Log.d(
                    "CurrentWeatherViewModel.fetchAndStoreCurrentLocalWeather",
                    "Fetching current local weather"
                )
                val lastLocation = locationViewModel.getLastLocation()

                if (lastLocation == null) {
                    Log.d(
                        "CurrentWeatherViewModel.fetchAndStoreCurrentLocalWeather",
                        "Last location is null, cannot fetch weather"
                    )
                    throw Exception("Last location is null")
                }

                Log.d(
                    "CurrentWeatherViewModel.fetchAndStoreCurrentLocalWeather",
                    "Last known location: ${lastLocation.first}, ${lastLocation.second}"
                )

                val coordinateString = "${lastLocation.first},${lastLocation.second}"
                _placeName.value =
                    GeocodingService.reverseGeocodingService.getPlaceName(
                        apiKey = apiKey.toString(),
                        latLng = coordinateString
                    ).placeName
                        ?: "Unknown Place"

                Log.d(
                    "CurrentWeatherViewModel.fetchAndStoreCurrentLocalWeather",
                    "Place name: ${_placeName.value}"
                )

                fetchCurrentWeatherByCoordinates(
                    lastLocation.first,
                    lastLocation.second,
                    unitTypes
                )
            } catch (e: Exception) {
                Log.e(
                    "CurrentWeatherViewModel.fetchAndStoreCurrentLocalWeather",
                    "Error fetching current local weather: ${e.message}"
                )
                _errorMessage.value = e.message.toString()
            } finally {
                _fetchInProgress.value = false
                Log.d(
                    "CurrentWeatherViewModel.fetchAndStoreCurrentLocalWeather",
                    "Finished fetching current local weather"
                )
            }
        }
    }

    /**
     * Fetches the current weather for a specified city.
     * @param city The name of the city to fetch the weather for.
     * @param unitTypes The unit types for the weather data (default is "metric").
     */
    fun fetchCurrentWeatherForCity(city: String, unitTypes: String = "metric") {
        _fetchInProgress.value = true
        Log.d(
            "CurrentWeatherViewModel.getCurrentWeatherForCity",
            "Fetching current weather for city: $city"
        )
        viewModelScope.launch {
            try {
                val location =
                    GeocodingService.geocodingService.getCoordinates(
                        apiKey = apiKey.toString(),
                        city = city
                    ).location
                if (location == null) {
                    Log.d("CurrentWeatherViewModel.getCurrentWeatherForCity", "Location is empty")
                    throw Exception("Location is empty")
                }

                _placeName.value = GeocodingService.reverseGeocodingService.getPlaceName(
                    apiKey = apiKey.toString(),
                    latLng = "${location.lat},${location.lng}"
                ).placeName ?: "Unknown Place"

                Log.d("CurrentWeatherViewModel.getCurrentWeatherForCity", "Location: $location")
                fetchCurrentWeatherByCoordinates(location.lat, location.lng, unitTypes)
            } catch (e: Exception) {
                Log.e(
                    "CurrentWeatherViewModel.getCurrentWeatherForCity",
                    "Error fetching current weather: ${e.message}"
                )
            } finally {
                _fetchInProgress.value = false
            }
        }
    }
}

