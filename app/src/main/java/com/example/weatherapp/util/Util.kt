package com.example.weatherapp.util

import android.content.Context
import android.util.Log

/**
 * This file contains functions to convert weather codes to human-readable strings and icons,
 * as well as a utility object to retrieve the Google Maps API key from the AndroidManifest.xml file.
 */
val clear = listOf(0, 1)
val foggy = listOf(45, 48)
val rainy = listOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82)
val cloudy = listOf(2, 3)
val snowy = listOf(71, 73, 75, 77, 85, 86)
val thunder = listOf(95, 96, 99)

/**
 * Converts a weather code to a human-readable string.
 *
 * @param weatherCode The WMO weather code representing the weather condition.
 * @return A string description of the weather condition, or "N/A" if the code is not recognized.
 */
fun weatherCodeToString(weatherCode: Int): String {
    return when (weatherCode) {
        in clear -> "Clear sky"
        in rainy -> "Rainy"
        in cloudy -> "Cloudy"
        in snowy -> "Snowy"
        in foggy -> "Foggy"
        in thunder -> "Thunderstorm"
        else -> "N/A"
    }
}


/**
 * Converts a weather code to an emoji icon.
 *
 * @param weatherCode The WMO weather code representing the weather condition.
 * @return A string containing the corresponding emoji icon, or a question mark if the code is not recognized.
 */
fun weatherCodeToIcon(weatherCode: Int?): String {
    return when (weatherCode) {
        in clear -> "☀️"
        in rainy -> "🌧️"
        in cloudy -> "☁️"
        in snowy -> "🌨️"
        in foggy -> "🌫️"
        in thunder -> "🌩️"
        else -> "❓"
    }
}

/**
 * Utility object to retrieve and provide the Google Maps API key from the AndroidManifest.xml file.
 */
object ApiKeyProvider {
    /**
     * Retrieves the Google Maps API key from the application's metadata.
     *
     * @param context The application context.
     * @return The API key as a String, or null if it could not be retrieved.
     */
    fun getApiKey(context: Context): String? {
        try {
            val applicationInfo = context.packageManager.getApplicationInfo(
                context.packageName,
                android.content.pm.PackageManager.GET_META_DATA
            )
            val bundle = applicationInfo.metaData
            val apiKey = bundle.getString("com.google.android.geo.API_KEY")
            return apiKey
        } catch (e: Exception) {
            Log.e("Util.ApiKeyProvider", "Error retrieving API key: ${e.message}")
            return null
        }
    }
}
