package com.example.weatherapp.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

/**
 * A composable that functions as the main menu of the weather app.
 * Contains buttons to navigate to different sections of the app:
 * - Current Weather
 * - 7-Day Forecast
 * - Settings
 * @param modifier Modifier to customize the appearance of the composable.
 * @param navController The NavController used for navigating to different screens.
 */
@Composable
fun MainMenu(
    modifier: Modifier,
    navController: NavController,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Button(
            modifier = modifier.size(500.dp, 100.dp),
            onClick = {
                navController.navigate("currentWeather")
            }
        ) {
            Text(text = "Current Weather", fontSize = 22.sp)
        }

        Button(
            modifier = modifier.size(500.dp, 100.dp),
            onClick = {
                navController.navigate("sevenDayForecast")
            }
        ) {
            Text(text = "7 Day Forecast", fontSize = 22.sp)
        }

        Button(
            modifier = modifier.size(500.dp, 100.dp),
            onClick = {
                navController.navigate("settings")
            }
        ) {
            Text(text = "Settings", fontSize = 22.sp)
        }
    }
}
