package com.bookifyapp.presentation.group

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupOnMapScreen(
    onBack: () -> Unit,
    groupId: Int,
    latitude: Double?,
    longitude: Double?,
    isGroupAdmin: Boolean
){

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
                        IconButton(onClick = { /* Handle admin actions */ }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Group Location")
                        }
                        IconButton(onClick = { /* Handle admin actions */ }) {
                            Icon(Icons.Default.Check, contentDescription = "Save Group Location")
                        }
                    }
                }
            )
        }
    ){padding ->

        Column(
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            Text(text = "Group Location Screen $groupId - $isGroupAdmin - $latitude - $longitude")
        }

    }

}