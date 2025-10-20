package com.example.weatherapp.composables

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import com.example.weatherapp.util.weatherCodeToIcon

/**
 * A composable function that displays a weather icon based on the provided weather code.
 *
 * @param weatherCode The WMO weather code representing the weather condition.
 * @param modifier Modifier to customize the appearance of the composable.
 */
@Composable
fun WeatherIcon(
    weatherCode: Int?,
    modifier: Modifier = Modifier
) {
    val icon = weatherCodeToIcon(weatherCode)
    Text(
        text = icon,
        fontSize = 64.sp,
        modifier = modifier
    )
}
