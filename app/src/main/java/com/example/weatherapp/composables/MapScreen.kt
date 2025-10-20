package com.example.weatherapp.composables

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState

/**
 * A composable that displays a Google Map and allows users to click on the map to select a location.
 * When a location is clicked, the coordinates are saved in a state variable and a marker is added to the map.
 * @param modifier Modifier to customize the appearance of the composable.
 * @param onClick Callback function that is invoked with the clicked coordinates.
 */
@Composable
fun MapScreen(modifier: Modifier, onClick: (latLng: LatLng) -> Unit) {
    var clickedCoordinates by remember { mutableStateOf(LatLng(0.0, 0.0)) }

    Column(
        modifier = modifier
            .fillMaxSize()
    ) {
        GoogleMap(
            modifier = modifier,
            onMapClick = { latLng ->
                onClick(latLng)
                clickedCoordinates = latLng
            },
        ) {
            if (clickedCoordinates != LatLng(0.0, 0.0)) {
                Log.d("MapScreen", "Marker added at: $clickedCoordinates")
                Marker(
                    state = MarkerState(clickedCoordinates),
                )
            }
        }
    }
}
