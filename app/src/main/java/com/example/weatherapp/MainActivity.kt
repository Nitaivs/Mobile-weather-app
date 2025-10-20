package com.example.weatherapp

import android.Manifest
import android.app.AlertDialog
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import com.example.weatherapp.composables.WeatherAppNavHost
import com.example.weatherapp.ui.theme.WeatherAppTheme
import com.example.weatherapp.viewmodel.LocationViewModel
import com.example.weatherapp.viewmodel.SettingsViewModel

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    private val requestPermissionLauncher = registerForActivityResult(
        RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Log.d("MainActivity", "Location permission granted")
        } else {
            Log.d("MainActivity", "Location permission denied")
        }
    }

    val settingsViewModel: SettingsViewModel by viewModels()
    val locationViewModel: LocationViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Log.d(
            "MainActivity",
            "Should show rationale: ${
                !ActivityCompat.shouldShowRequestPermissionRationale(
                    this,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            }"
        )
        when {
            locationViewModel.checkLocationPermission() -> {
                Log.d("MainActivity", "Location permission already granted")
            }

            ActivityCompat.shouldShowRequestPermissionRationale(
                this, Manifest.permission.ACCESS_COARSE_LOCATION
            ) -> {
                Log.d("MainActivity", "Location permission rationale should be shown")
                AlertDialog.Builder(this).apply {
                    setTitle("Location Permission Required")
                    setMessage(
                        """
                            This app requires access to your location to provide automatic local weather updates.
                            Local weather updates can still manually be fetched by manually entering your location, even without granting this permission.
                        """.trimIndent()
                    )
                    setPositiveButton("OK") { _, _ ->
                        requestPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    }
                    setNegativeButton("Cancel") { dialog, _ ->
                        dialog.dismiss()
                    }
                }.create().show()
            }

            else -> {
                Log.d("MainActivity", "Requesting location permission")
                requestPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
            }
        }

        setContent {
            val isDarkMode = settingsViewModel.isDarkMode.observeAsState(initial = false)
            WeatherAppTheme(darkTheme = isDarkMode.value) {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        WeatherAppNavHost(modifier = Modifier.padding(12.dp))
                    }
                }
            }
        }
    }
}





