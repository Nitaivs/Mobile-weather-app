package com.example.weatherapp.composables

import android.util.Log.e
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.weatherapp.viewmodel.ForecastViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * A composable function that displays detailed weather information from the forecast for a specific date.
 * Shows the following details:
 * - An icon representing the overall weather condition for the day.
 * - The date in a formatted string.
 * - The average temperature for the day.
 * - Sunrise and sunset times.
 * - The average humidity for the day.
 * - The total precipitation for the day.
 * - The average wind speed for the day.
 *
 * @param modifier Modifier to customize the appearance of the composable.
 * @param date A string representing the date for which the weather details are to be displayed.
 * @param forecastViewModel The ViewModel that manages the forecast data and fetching logic.
 */
@Composable
fun WeatherDetailsScreen(
    modifier: Modifier = Modifier,
    date: String,
    forecastViewModel: ForecastViewModel
) {
    val dateFormatter = DateTimeFormatter.ofPattern("E, dd MMM yyyy")
    val forecastList = forecastViewModel.forecastList
    val forecastUnits = forecastViewModel.forecastUnits
    val forecastItem = forecastList.find { it.date == date }
    var formattedDate: String? = null
    try {
        formattedDate = dateFormatter.format(LocalDate.parse(date))
    } catch (e: Exception) {
        e("WeatherDetailsScreen", "Error parsing date: $date", e)
    }

    Column(
        modifier = modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        WeatherIcon(
            weatherCode = forecastItem?.weatherCode ?: 0,
            modifier = modifier
                .padding(bottom = 16.dp)
        )

        Text(
            text = if (forecastItem != null) {
                """
                    Date: ${formattedDate ?: date}
                    
                    Average Temperature: ${forecastItem.meanTemperature} ${forecastUnits.temperatureUnit}
                    
                    Sunrise: ${forecastItem.sunriseTime}
                    
                    Sunset: ${forecastItem.sunsetTime}
                    
                    Humidity: ${forecastItem.meanHumidity} ${forecastUnits.humidityUnit}
                    
                    Precipitation: ${forecastItem.precipitation} ${forecastUnits.precipitationUnit}
                    
                    Wind Speed: ${forecastItem.windSpeed} ${forecastUnits.windSpeedUnit}
                    """.trimIndent()
            } else {
                "No data available for this date."
            },
        )
    }
}
