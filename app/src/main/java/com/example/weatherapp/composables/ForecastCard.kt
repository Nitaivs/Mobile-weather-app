package com.example.weatherapp.composables

import android.util.Log.e
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Composable function to display a card with weather forecast information.
 * Acts as a button to navigate to another composable that shows more details about the weather for the specified date.
 * @param navController The NavController used for navigating to the forecast details screen.
 * @param modifier Modifier to customize the appearance of the composable.
 * @param date A string representation of the date of the forecast.
 * @param weatherCode An integer WMO weather code representing the weather condition for the day.
 */
@Composable
fun ForecastCard(
    navController: NavController,
    modifier: Modifier = Modifier,
    date: String,
    weatherCode: Int,
) {
    val dateFormatter = DateTimeFormatter.ofPattern("E, dd MMM yyyy")
    var formattedDate: String? = null
    try {
        formattedDate = dateFormatter.format(LocalDate.parse(date))
    } catch (e: Exception) {
        e("ForecastCard", "Error parsing date: $date", e)
    }
    Card(
        modifier = modifier.clickable {
            navController.navigate("weatherDetails/$date")
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            WeatherIcon(
                modifier = Modifier,
                weatherCode = weatherCode,
            )
            Text(
                text = formattedDate ?: date
            )
        }
    }
}
