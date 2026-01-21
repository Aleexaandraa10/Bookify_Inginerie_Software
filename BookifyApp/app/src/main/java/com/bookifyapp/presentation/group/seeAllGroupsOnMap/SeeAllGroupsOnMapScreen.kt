package com.bookifyapp.presentation.group.seeAllGroupsOnMap

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@Composable
fun SeeAllGroupsOnMapScreen(
    onBack: () -> Unit,
    viewModel: SeeAllGroupsOnMapViewModel = hiltViewModel()
) {

    val locationsList by viewModel.locations.collectAsState()

    val cameraPosition = rememberCameraPositionState{
        position = CameraPosition.fromLatLngZoom(LatLng(44.4268, 26.1025), 12f)
    }

    Column(modifier = Modifier.fillMaxSize()) {

        Box(modifier = Modifier.fillMaxSize()){
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPosition,
                properties = MapProperties(),
                uiSettings = MapUiSettings(),
            ) {
                locationsList.forEach {groupLocation ->
                    Marker(
                        state = MarkerState(position = groupLocation.location),
                        title = groupLocation.name,
                        onClick = {
                            viewModel.onMarkerClick(groupLocation)
                            false
                        }
                        )
                }
            }
        }

        LaunchedEffect(viewModel.selectedLatLng) {
            viewModel.selectedLatLng?.let { location ->
                cameraPosition.animate(
                    update = CameraUpdateFactory.newCameraPosition(CameraPosition.fromLatLngZoom (location, 15f)),
                    durationMs = 1000
                )
            }
        }
    }

}