package com.bookifyapp.presentation.group

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupOnMapScreen(
    onBack: () -> Unit,
    groupId: Int,
    latitude: Double?,
    longitude: Double?,
    isGroupAdmin: Boolean,
    viewModel: GroupOnMapViewModel = hiltViewModel()
){

    val isInEditMode by viewModel.isInEditMode.collectAsState()

    val selectedLatLng by viewModel.selectedLatLng.collectAsState()

    val context = LocalContext.current


    val cameraPosition = rememberCameraPositionState{
        position = CameraPosition.fromLatLngZoom(
            if(latitude != null && longitude != null){
                LatLng(latitude, longitude)
            } else{
                LatLng(44.4268, 26.1025)
            },
            12f
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Group Location",
                    style = MaterialTheme.typography.titleMedium)},
                windowInsets = WindowInsets(0.dp),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    if (isGroupAdmin) {
                        if(!isInEditMode){
                            IconButton(onClick = { viewModel.isInEditMode.value = true }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Group Location")
                            }
                        }
                        else{
                            IconButton(onClick = {
                                viewModel.isInEditMode.value = false

                                val latLng = selectedLatLng

                                if(latLng != null){
                                    viewModel.updateGroupLocation(
                                        groupId = groupId,
                                        latitude = latLng.latitude,
                                        longitude = latLng.longitude
                                    )
                                }

                                viewModel.clearSelectedLocation()

                                onBack()
                                Toast.makeText(context, "Group Location Updated", Toast.LENGTH_SHORT).show()
                            }) {
                                Icon(Icons.Default.Check, contentDescription = "Save Group Location")
                            }

                            IconButton(onClick = {
                                viewModel.isInEditMode.value = false
                                viewModel.clearSelectedLocation()
                            }) {
                                Icon(Icons.Default.Close, contentDescription = "Cancel")
                            }
                        }



                    }
                }
            )
        }
    ){padding ->

        if(!isGroupAdmin){

            if(latitude == null && longitude == null){
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center,
                ){
                    Text("This group doesn't have a location set")
                }
            }
            else{
                Box(modifier = Modifier.fillMaxSize().padding(padding)){
                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPosition,
                        properties = MapProperties(),
                        uiSettings = MapUiSettings(),
                    ) {
                        Marker(
                            state = MarkerState(position = LatLng(latitude!!, longitude!!))
                        )

                    }
                }
            }

        }
        else{
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                if(latitude == null && longitude == null){
                    Text("This group doesn't have a location set. Please set one")
                }
                Box(modifier = Modifier.fillMaxSize()){
                    GoogleMap(
                        modifier = Modifier.fillMaxSize(),
                        cameraPositionState = cameraPosition,
                        properties = MapProperties(),
                        uiSettings = MapUiSettings(),
                        onMapLongClick = {
                            if(isInEditMode){
                                viewModel.onMapLongClick(it)
                            }
                        }
                    ) {
                        if(latitude != null && longitude != null){
                            Marker(
                                state = MarkerState(position = LatLng(latitude, longitude)),
                                icon = BitmapDescriptorFactory.defaultMarker(
                                    BitmapDescriptorFactory.HUE_AZURE
                                )
                            )
                        }

                        if(selectedLatLng != null){
                            val loc = selectedLatLng
                            if(loc != null){
                                Marker(
                                    state = MarkerState(position = loc)
                                )
                            }
                        }

                    }
                }

                Text(text = "Group Location Screen $groupId - $isGroupAdmin - $latitude - $longitude")
            }
        }

    }

}