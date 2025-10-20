package com.example.weatherapp.network

import android.util.Log
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializer
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import kotlin.jvm.java

/**
 * An interface that provides a service and methods for interacting with the Google Geocoding API.
 * Includes methods for getting coordinates by a city's name and for getting a place name by coordinates.
 * Uses Retrofit for network calls and Gson for JSON parsing.
 */
interface GeocodingService {
    /**
     * Companion object that provides a Retrofit client for making API calls to the Google Geocoding API.
     * Contains two Gson deserializers for parsing JSON responses:
     * - `GEOCODER_GSON`: Parses responses for getting coordinates by city name.
     * - `REVERSE_GEOCODER_GSON`: Parses responses for getting place names by coordinates.
     */
    companion object RetrofitClient {
        private const val BASE_URL = "https://maps.googleapis.com/maps/api/"
        // GSON deserializer for parsing responses for getting coordinates by city name
        private val GEOCODER_GSON: Gson = GsonBuilder()
            .registerTypeAdapter(LocationResponse::class.java, JsonDeserializer { json, _, _ ->
                try {
                    Log.d("GeocodingService.GeocoderGson", "Parsing JSON: $json")
                    val results = json.asJsonObject.getAsJsonArray("results")
                    Log.d("GeocodingService.GeocoderGson", "Results: $results")
                    if (results.size() > 0) {
                        val firstResult = results[0].asJsonObject
                        val geometry = firstResult.getAsJsonObject("geometry")
                        val location = geometry.getAsJsonObject("location")
                        LocationResponse(
                            location = Location(
                                lat = location.get("lat").asDouble,
                                lng = location.get("lng").asDouble
                            )
                        )
                    } else {
                        LocationResponse(null)
                    }
                } catch (e: Exception) {
                    Log.e("GeocodingService.GeocoderGson", "Error parsing JSON: ${e.message}")
                    return@JsonDeserializer LocationResponse(null)
                }
            }).create()

        // GSON deserializer for parsing responses for getting place names by coordinates
        private val REVERSE_GEOCODER_GSON: Gson = GsonBuilder()
            .registerTypeAdapter(NameResponse::class.java, JsonDeserializer { json, _, _ ->
                try {
                    val results = json.asJsonObject.getAsJsonArray("results")
                    Log.d("GeocodingService.ReverseGeocoderGson", "Results: ${results}")
                    var locality: String? = null
                    var country: String? = null
                    // Iterate through the results to find locality and country
                    for (i in 0 until results.size()) {
                        if (locality != null && country != null) {
                            break
                        }

                        val result = results[i].asJsonObject

                        if (!result.has("address_components")) {
                            continue
                        }

                        val addressComponents = result.getAsJsonArray("address_components")

                        // Find the first property with type "locality" or "administrative_area_level_1"
                        if (locality == null) {
                            for (j in 0 until addressComponents.size()) {
                                if (locality != null) {
                                    break
                                }
                                val property = addressComponents[j].asJsonObject
                                val types = property.getAsJsonArray("types")
                                // Check if the types array contains "locality" or "administrative_area_level_1"
                                if ((0 until types.size()).any { k ->
                                        types[k].asString == "locality" ||
                                                types[k].asString == "administrative_area_level_1"
                                    }) {
                                    locality = property.get("long_name").asString
                                }
                            }
                        }

                        // Find the first property with type "country"
                        if (country == null) {
                            for (j in 0 until addressComponents.size()) {
                                if (country != null) {
                                    break
                                }
                                val property = addressComponents[j].asJsonObject
                                val types = property.getAsJsonArray("types")
                                // Check if the types array contains "country"
                                if ((0 until types.size()).any { k ->
                                        types[k].asString == "country"
                                    }) {
                                    country = property.get("long_name").asString
                                }
                            }
                        }
                    }

                    val placeName = when {
                        (locality != null && country != null) -> "$locality, $country"
                        else -> {
                            locality ?: country ?: "Unknown Place"
                        }
                    }

                    NameResponse(
                        placeName = placeName
                    )

                } catch (e: Exception) {
                    Log.e(
                        "GeocodingService.ReverseGeocoderGson",
                        "Error parsing JSON: ${e.message}"
                    )
                    return@JsonDeserializer NameResponse(placeName = "Unknown Place")
                }
            }).create()

        // Service for getting coordinates by city name
        val geocodingService: GeocodingService by lazy {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create(GEOCODER_GSON))
                .build()
                .create(GeocodingService::class.java)
        }

        // Service for getting place name by coordinates
        val reverseGeocodingService: GeocodingService by lazy {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create(REVERSE_GEOCODER_GSON))
                .build()
                .create(GeocodingService::class.java)
        }
    }

    /**
     * Gets the coordinates (latitude and longitude) for a given city name.
     *
     * @param apiKey API key for accessing the Google Geocoding API.
     * @param city The name of the city to get coordinates for.
     * @return A [LocationResponse] containing the coordinates of the city.
     */
    @GET("geocode/json")
    suspend fun getCoordinates(
        @Query("key") apiKey: String,
        @Query("address") city: String,
    ): LocationResponse

    /**
     * Gets the locality and/or country name for a given latitude and longitude.
     *
     * @param latLng A string representing the latitude and longitude in the format "latitude,longitude" (e.g "61.4971,23.7526").
     * @param resultType The type of result to return, default is "locality|administrative_area_level_1|country".
     * @param apiKey API key for accessing the Google Geocoding API.
     */
    @GET("geocode/json")
    suspend fun getPlaceName(
        @Query("latlng") latLng: String,
        @Query("result_type") resultType: String = "locality|administrative_area_level_1|country",
        @Query("key") apiKey: String,
    ): NameResponse
}

/**
 * Data class for responses that contain a place name.
 *
 * @property placeName The name of the place, which may be null if not found.
 */
data class NameResponse(
    val placeName: String? = null
)

/**
 * Data class for responses that contain location data.
 *
 * @property location The geographical location, which may be null if not found.
 */
data class LocationResponse(
    val location: Location?
)

/**
 * Data class representing a geographical location with latitude and longitude.
 *
 * @property lat The latitude of the location.
 * @property lng The longitude of the location.
 */
data class Location(
    val lat: Double,
    val lng: Double
)
