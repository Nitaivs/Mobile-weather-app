package com.example.weatherapp.viewmodel

import android.app.Application
import android.content.pm.PackageManager
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.tasks.await

/**
 * ViewModel for managing location data and related permissions.
 * Provides methods to get the last known location of the device.
 * @param application The application context.
 *
 * @property fusedLocationClient A client for accessing the device's location.
 */
class LocationViewModel(application: Application) : AndroidViewModel(application) {
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(application)

    /**
     * Retrieves the last known location of the device.
     * Checks if location permission is granted before attempting to get the location.
     * @return A Pair containing latitude and longitude if available, or null if permission is not granted or no location is available.
     */
    suspend fun getLastLocation(): Pair<Double, Double>? {
        if (!checkLocationPermission()) {
            Log.d("LocationViewModel", "Location permission not granted")
            return null
        }
        try {
            val location = fusedLocationClient.lastLocation.await()
            if (location == null) {
                Log.d("LocationViewModel", "No last known location available")
                return null
            }
            Log.d(
                "LocationViewModel",
                "Last known location: ${location.latitude}, ${location.longitude}"
            )
            return Pair(location.latitude, location.longitude)
        } catch (e: Exception) {
            Log.e("LocationViewModel", "Error getting last location: ${e.message}")
        }
        return null
    }

    /**
     * Checks if the application has permission to access coarse location.
     * @return True if permission is granted, false otherwise.
     */
    fun checkLocationPermission(): Boolean {
        Log.d("LocationViewModel.checkLocationPermission", "Checking location permission")
        return ContextCompat.checkSelfPermission(
            getApplication(),
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
}
