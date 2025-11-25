package com.bookifyapp.presentation.main

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun SettingsScreen(
    onLogout: () -> Unit
){
    Column {
        Text("Settings")
        Button(onClick = onLogout) {
            Text("Logout")
        }
    }
}
