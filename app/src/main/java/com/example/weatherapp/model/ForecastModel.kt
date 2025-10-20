package com.example.weatherapp.model

import kotlinx.serialization.Serializable

/**
 * Data class that contains the weather forecast for a specific date.
 *
 * @property date The date of the forecast in ISO 8601 format (YYYY-MM-DD).
 * @property weatherCode The WMO weather code representing the weather condition for the day.
 * @property weatherCodeString A string representation of the weather condition based on the WMO code.
 * @property meanTemperature The average temperature for the day.
 * @property minTemperature The minimum temperature for the day.
 * @property maxTemperature The maximum temperature for the day.
 * @property sunriseTime The time of sunrise for the day in ISO 8601 format (HH:mm).
 * @property sunsetTime The time of sunset for the day in ISO 8601 format (HH:mm).
 * @property meanHumidity The average humidity for the day as a percentage.
 * @property precipitation The total precipitation for the day.
 * @property windSpeed The average wind speed for the day.
 */
@Serializable
data class ForecastItem(
    val date: String,
    val weatherCode: Int,
    val weatherCodeString: String,
    val meanTemperature: Double,
    val minTemperature: Double,
    val maxTemperature: Double,
    val sunriseTime: String,
    val sunsetTime: String,
    val meanHumidity: Double,
    val precipitation: Double,
    val windSpeed: Double,
)

/**
 * Data class that contains a list of forecast items.
 *
 * @property forecast A list of [ForecastItem] objects, each representing the weather forecast for a specific date.
 */
@Serializable
data class ForecastItemList(
    val forecast: List<ForecastItem>
)

