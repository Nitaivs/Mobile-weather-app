package com.example.weatherapp.viewmodel

import android.app.Application
import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.model.ForecastItem
import com.example.weatherapp.model.ForecastItemList
import com.example.weatherapp.network.ForecastUnits
import com.example.weatherapp.network.GeocodingService
import com.example.weatherapp.network.SevenDayForecastResponse
import com.example.weatherapp.network.WeatherAPIService
import com.example.weatherapp.util.ApiKeyProvider
import com.example.weatherapp.util.weatherCodeToString
import kotlinx.coroutines.launch

/**
 * ViewModel for managing weather forecast data.
 * Provides methods to fetch the forecast by coordinates or city name.
 * @param application The application context.
 *
 * @property apiKey The API key for the Google Geocoding API.
 * @property forecastList A mutable state list for storing forecast items.
 * @property forecastUnits A mutable state for storing the units the forecast is reported in.
 * @property fetchInProgress A mutable state indicating if a fetch operation is in progress.
 * @property errorMessage A mutable state for storing any error messages encountered during fetching.
 * @property placeName A mutable state for storing the name of the place associated with the fetched forecast.
 */
class ForecastViewModel(application: Application) : AndroidViewModel(application) {
    private val apiKey = ApiKeyProvider.getApiKey(application)
    private val _forecastList: SnapshotStateList<ForecastItem> = mutableStateListOf<ForecastItem>()
    val forecastList: List<ForecastItem>
        get() = _forecastList

    private val _forecastUnits = mutableStateOf<ForecastUnits?>(null)
    val forecastUnits: ForecastUnits
        get() = _forecastUnits.value ?: ForecastUnits(
            temperatureUnit = "",
            windSpeedUnit = "kmh",
            precipitationUnit = "mm",
            humidityUnit = "%"
        )

    private var _fetchInProgress = mutableStateOf(false)
    val fetchInProgress: Boolean
        get() = _fetchInProgress.value

    private var _errorMessage = mutableStateOf("")
    val errorMessage: String
        get() = _errorMessage.value

    private var _placeName = mutableStateOf("")
    val placeName: String
        get() = _placeName.value

    init {
        Log.d("ForecastViewModel", "ViewModel initialized")
    }

    /**
     * Fetches the weather forecast for the next seven days based on the provided coordinates.
     * @param latitude The latitude of the location.
     * @param longitude The longitude of the location.
     * @param unitTypes The unit types for the weather data (default is "metric").
     */
    fun getForecastByCoordinates(
        latitude: Double,
        longitude: Double,
        unitTypes: String = "metric"
    ) {
        Log.d("ForecastViewModel", "getForecastByCoordinates called")
        _fetchInProgress.value = true
        viewModelScope.launch {
            try {
                Log.d("ForecastViewModel", "Coordinates: $latitude, $longitude")
                val response = if (unitTypes == "metric") {
                    WeatherAPIService.service.getSevenDayForecast(
                        latitude,
                        longitude,
                    )
                } else {
                    WeatherAPIService.service.getSevenDayForecast(
                        latitude,
                        longitude,
                        windSpeedUnit = "mph",
                        temperatureUnit = "fahrenheit",
                        precipitationUnit = "inch"
                    )
                }
                Log.d("ForecastViewModel", "Response: $response")
                val forecastItemList = toForecastItemList(response)
                if (forecastItemList.forecast.isEmpty()) {
                    Log.d("ForecastViewModel", "No forecast data available")
                }
                _forecastUnits.value = response.dailyUnits
                _forecastList.clear()
                Log.d("ForecastViewModel", "ForecastItemList: $forecastItemList")
                val coordinateString = "$latitude,$longitude"
                _placeName.value = GeocodingService.reverseGeocodingService.getPlaceName(
                    apiKey = apiKey.toString(),
                    latLng = coordinateString
                ).placeName.toString()
                _forecastList.addAll(forecastItemList.forecast)
                _errorMessage.value = ""
            } catch (e: Exception) {
                Log.e("ForecastViewModel", "Error fetching forecast: ${e.message}")
                _errorMessage.value = e.message.toString()
            } finally {
                _fetchInProgress.value = false
                Log.d("ForecastViewModel", "getForecastByCoordinates finished")
            }
        }
    }

    /**
     * Fetches the weather forecast for the next seven days for the specified city.
     * @param city The name of the city to fetch the forecast for.
     * @param unitTypes The unit types for the weather data (default is "metric").
     */
    fun getForecastForCity(city: String, unitTypes: String = "metric") {
        _fetchInProgress.value = true
        Log.d("ForecastViewModel", "getForecastForCity called")
        viewModelScope.launch {
            try {
                Log.d("ForecastViewModel", "City: $city")
                val geocodingResponse =
                    GeocodingService.geocodingService.getCoordinates(
                        apiKey = apiKey.toString(),
                        city
                    )
                Log.d("ForecastViewModel", "GeocodingResponse: $geocodingResponse")
                val location = geocodingResponse.location
                if (location == null) {
                    throw Exception("Location is empty")
                }
                val response = if (unitTypes == "metric") {
                    WeatherAPIService.service.getSevenDayForecast(
                        location.lat,
                        location.lng
                    )
                } else {
                    WeatherAPIService.service.getSevenDayForecast(
                        location.lat,
                        location.lng,
                        windSpeedUnit = "mph",
                        temperatureUnit = "fahrenheit",
                        precipitationUnit = "inch"
                    )
                }
                Log.d("ForecastViewModel", "Response: $response")
                if (response.daily.dates.isEmpty()) {
                    throw Exception("No forecast data available")
                }
                _forecastUnits.value = response.dailyUnits
                val coordinateString = "${location.lat},${location.lng}"
                _placeName.value = GeocodingService.reverseGeocodingService.getPlaceName(
                    apiKey = apiKey.toString(),
                    latLng = coordinateString
                ).placeName.toString()
                val forecastItemList = toForecastItemList(response)
                Log.d("ForecastViewModel", "ForecastItemList: $forecastItemList")
                _forecastList.clear()
                _forecastList.addAll(forecastItemList.forecast)
                _errorMessage.value = ""
            } catch (e: Exception) {
                Log.e("ForecastViewModel", "Error fetching forecast: ${e.message}")
                _errorMessage.value = e.message.toString()
            } finally {
                _fetchInProgress.value = false
                Log.d("ForecastViewModel", "getForecastForCity finished")
            }
        }
    }
}


/**
 * Converts a SevenDayForecastResponse to a ForecastItemList.
 *
 * @param response The response containing the seven-day forecast data.
 * @return A [ForecastItemList] containing a list of [ForecastItem] objects.
 */
fun toForecastItemList(response: SevenDayForecastResponse): ForecastItemList {
    val itemList = mutableListOf<ForecastItem>()
    for (i in response.daily.dates.indices) {
        val date = response.daily.dates[i]
        val weatherCode = response.daily.weatherCodes[i]
        val weatherCodeString = weatherCodeToString(weatherCode)
        val meanTemperature = response.daily.meanTemperatures[i]
        val minTemperature = response.daily.minTemperatures[i]
        val maxTemperature = response.daily.maxTemperatures[i]
        val sunriseTime = response.daily.sunriseTimes[i].split('T')[1]
        val sunsetTime = response.daily.sunsetTimes[i].split('T')[1]
        val meanHumidity = response.daily.meanHumidity[i]
        val precipitation = response.daily.precipitation[i]
        val windSpeed = response.daily.windSpeeds[i]

        itemList.add(
            ForecastItem(
                date,
                weatherCode,
                weatherCodeString,
                meanTemperature,
                minTemperature,
                maxTemperature,
                sunriseTime,
                sunsetTime,
                meanHumidity,
                precipitation,
                windSpeed
            )
        )
    }
    return ForecastItemList(itemList)
}
