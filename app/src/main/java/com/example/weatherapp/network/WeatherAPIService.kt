package com.example.weatherapp.network

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * An interface that provides a service and and methods for interacting with the Open Meteo Weather API.
 * Includes methods for getting current weather and a 7-day weather forecast.
 * Uses Retrofit for network calls and Kotlinx Serialization for JSON parsing.
 */
interface WeatherAPIService {
    /**
     * Companion object that provides a Retrofit client for making API calls to the Open Meteo Weather API.
     * Contains a JSON converter for parsing JSON responses.
     */
    companion object RetrofitClient {
        private const val BASE_URL = "https://api.open-meteo.com/"

        val json = Json {
            ignoreUnknownKeys = true
            isLenient = true
            coerceInputValues = true
            prettyPrint = true
            classDiscriminator = "type"
        }

        // Retrofit client for interacting with the Open Meteo Weather API
        val service: WeatherAPIService by lazy {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(WeatherAPIService::class.java)
        }
    }

    /**
     * Gets the current weather for a given latitude and longitude.
     * @param latitude The latitude of the location.
     * @param longitude The longitude of the location.
     * @param current A comma-separated list of current weather parameters to retrieve.
     * By default, fetches relative humidity, temperature, rain, weather code, and wind speed.
     * @param timezone The timezone to use for the response. Defaults to "auto".
     * @param windSpeedUnit Optional unit for wind speed (e.g., "mph", "km/h").
     * If not provided, defaults to the API's default unit.
     * @param temperatureUnit Optional unit for temperature (e.g., "fahrenheit", "celsius").
     * If not provided, defaults to the API's default unit.
     * @param precipitationUnit Optional unit for precipitation (e.g., "inch", "mm").
     * If not provided, defaults to the API's default unit.
     * @return A [CurrentWeatherResponse] containing the current weather data.
     */
    @GET("v1/forecast")
    suspend fun getCurrentWeather(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("current") current: String = "relative_humidity_2m,temperature_2m,rain,weather_code,wind_speed_10m",
        @Query("timezone") timezone: String = "auto",
        @Query("wind_speed_unit") windSpeedUnit: String? = null,
        @Query("temperature_unit") temperatureUnit: String? = null,
        @Query("precipitation_unit") precipitationUnit: String? = null,
    ): CurrentWeatherResponse

    /**
     * Gets a 7-day weather forecast for a given latitude and longitude.
     * @param latitude The latitude of the location.
     * @param longitude The longitude of the location.
     * @param daily A comma-separated list of daily weather parameters to retrieve.
     * By default, fetches mean temperature, weather code, sunrise time, sunset time, max and min temperatures,
     * mean wind speed, total precipitation, and mean relative humidity.
     * @param timezone The timezone to use for the response. Defaults to "auto".
     * @param windSpeedUnit Optional unit for wind speed (e.g., "mph", "km/h").
     * If not provided, defaults to the API's default unit.
     * @param temperatureUnit Optional unit for temperature (e.g., "fahrenheit", "celsius").
     * If not provided, defaults to the API's default unit.
     * @param precipitationUnit Optional unit for precipitation (e.g., "inch", "mm").
     * If not provided, defaults to the API's default unit.
     * @return A [SevenDayForecastResponse] containing the 7-day weather forecast data.
     */
    @GET("v1/forecast?")
    suspend fun getSevenDayForecast(
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("daily") daily: String = "temperature_2m_mean,weather_code,sunrise,sunset,temperature_2m_max,temperature_2m_min,wind_speed_10m_mean,precipitation_sum,relative_humidity_2m_mean",
        @Query("timezone") timezone: String = "auto",
        @Query("wind_speed_unit") windSpeedUnit: String? = null,
        @Query("temperature_unit") temperatureUnit: String? = null,
        @Query("precipitation_unit") precipitationUnit: String? = null,
    ): SevenDayForecastResponse
}

/**
 * Data class contain the response for the current weather API call.
 *
 * @property latitude the latitude of the location.
 * @property longitude the longitude of the location.
 * @property currentValues a [CurrentWeather] object containing the current weather values.
 * @property currentUnits  a [CurrentUnits] object containing the units for the current weather values.
 */
@Serializable
data class CurrentWeatherResponse(
    val latitude: Double,
    val longitude: Double,
    @SerialName("current")
    val currentValues: CurrentWeather,
    @SerialName("current_units")
    val currentUnits: CurrentUnits,
)

/**
 * Data class containing the current weather data for a specific location.
 * @property date The date and time of the weather data in ISO 8601 format (YYYY-MM-DDTHH:mm:ssZ).
 * @property temperature The current temperature.
 * @property weatherCode The WMO weather code representing the current weather condition.
 * @property humidity The current relative humidity as a percentage.
 * @property windSpeed The current wind speed.
 * @property rain The amount of rain.
 */
@Serializable
data class CurrentWeather(
    @SerialName("time")
    val date: String,
    @SerialName("temperature_2m")
    val temperature: Double,
    @SerialName("weather_code")
    val weatherCode: Int,
    @SerialName("relative_humidity_2m")
    val humidity: Double,
    @SerialName("wind_speed_10m")
    val windSpeed: Double,
    val rain: Double
)

/**
 * Data class containing the units for the current weather values.
 * @property temperature The unit for temperature (e.g., "°C", "°F").
 * @property weatherCode The weather code as a string.
 * @property rain The unit for rain (e.g., "mm", "inch").
 * @property humidity The unit for relative humidity (usually a percentage).
 * @property windSpeed The unit for wind speed (e.g., "km/h", "mph").
 */
@Serializable
data class CurrentUnits(
    @SerialName("temperature_2m")
    val temperature: String,
    @SerialName("weather_code")
    val weatherCode: String,
    val rain: String,
    @SerialName("relative_humidity_2m")
    val humidity: String,
    @SerialName("wind_speed_10m")
    val windSpeed: String,
)

/**
 * Data class containing the response for the 7-day weather forecast API call.
 * @property latitude The latitude of the location for which the forecast is provided.
 * @property longitude The longitude of the location for which the forecast is provided.
 * @property daily A [DailyForecast] object containing the daily weather forecast data.
 * @property dailyUnits A [ForecastUnits] object containing the units for the daily weather forecast values.
 */
@Serializable
data class SevenDayForecastResponse(
    val latitude: Double,
    val longitude: Double,
    val daily: DailyForecast,
    @SerialName("daily_units")
    val dailyUnits: ForecastUnits,
)

/**
 * Data class containing the daily weather forecast data for a 7-day period.
 * * @property dates A list of dates in ISO 8601 format (YYYY-MM-DD) for each day in the forecast.
 * * @property weatherCodes A list of WMO weather codes representing the weather condition for each day.
 * * @property meanTemperatures A list of mean temperatures for each day in the forecast.
 * * @property maxTemperatures A list of maximum temperatures for each day in the forecast.
 * * @property minTemperatures A list of minimum temperatures for each day in the forecast.
 * * @property sunriseTimes A list of sunrise times for each day in ISO 8601 format (HH:mm).
 * * @property sunsetTimes A list of sunset times for each day in ISO 8601 format (HH:mm).
 * * @property meanHumidity A list of mean relative humidity values for each day as a percentage.
 * * @property precipitation A list of total precipitation values for each day.
 * * * @property windSpeeds A list of mean wind speeds for each day.
 */
@Serializable
data class DailyForecast(
    @SerialName("time")
    val dates: List<String>,
    @SerialName("weather_code")
    val weatherCodes: List<Int>,
    @SerialName("temperature_2m_mean")
    val meanTemperatures: List<Double>,
    @SerialName("temperature_2m_max")
    val maxTemperatures: List<Double>,
    @SerialName("temperature_2m_min")
    val minTemperatures: List<Double>,
    @SerialName("sunrise")
    val sunriseTimes: List<String>,
    @SerialName("sunset")
    val sunsetTimes: List<String>,
    @SerialName("relative_humidity_2m_mean")
    val meanHumidity: List<Double>,
    @SerialName("precipitation_sum")
    val precipitation: List<Double>,
    @SerialName("wind_speed_10m_mean")
    val windSpeeds: List<Double>,
)

/**
 * Data class containing the units for the daily weather forecast values.
 * * @property temperatureUnit The unit for temperature (e.g., "°C", "°F").
 * * @property windSpeedUnit The unit for wind speed (e.g., "km/h", "mph").
 * * @property precipitationUnit The unit for precipitation (e.g., "mm", "inch").
 * * @property humidityUnit The unit for relative humidity (usually a percentage).
 */
@Serializable
data class ForecastUnits(
    @SerialName("temperature_2m_mean")
    val temperatureUnit: String,
    @SerialName("wind_speed_10m_mean")
    val windSpeedUnit: String,
    @SerialName("precipitation_sum")
    val precipitationUnit: String,
    @SerialName("relative_humidity_2m_mean")
    val humidityUnit: String,
)

