package com.bookifyapp.presentation.main.profile.detailsBook

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailsScreen(
    navController: NavHostController,
    viewModel: BookDetailsViewModel = hiltViewModel(),
) {


    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(state.successMessage) {
        state.successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            //navController.popBackStack()
        }
    }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Book Details") }) }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {

            // -----------------------
            // TITLE + AUTHOR
            // -----------------------
            Text(text = viewModel.title, style = MaterialTheme.typography.headlineSmall)
            Text(text = "by ${viewModel.author}", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(20.dp))


            // -----------------------
            // STATUS – dropdown
            // -----------------------
            val statuses = listOf("To Read", "Reading", "Read")
            var expanded by remember { mutableStateOf(false) }

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded }
            ) {
                OutlinedTextField(
                    value = viewModel.status,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Status") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )

                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    statuses.forEach { status ->
                        DropdownMenuItem(
                            text = { Text(status) },
                            onClick = {
                                viewModel.onStatusChanged(status)
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))


            // -----------------------
            // RATING – slider
            // -----------------------
            Text("Rating: ${viewModel.rating}/5")
            Slider(
                value = viewModel.rating.toFloat(),
                onValueChange = { viewModel.rating = it.toInt() },
                steps = 3, // 1–5
                valueRange = 1f..5f
            )

            Spacer(Modifier.height(20.dp))


            // -----------------------
            // CURRENT PAGE – slider
            // -----------------------
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            ) {
                Text(
                    text = "Current Page",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    OutlinedTextField(
                        value = viewModel.currentPage.toString(),
                        onValueChange = { newText ->
                            // acceptă doar cifre, ignoră ce nu e numeric
                            val digits = newText.filter { it.isDigit() }
                            if (digits.isNotEmpty()) {
                                viewModel.currentPage = digits.toInt()
                            }
                        },
                        modifier = Modifier.width(100.dp),
                        singleLine = true,
                        label = { Text("Page") },
                        keyboardOptions = KeyboardOptions.Default.copy(
                            keyboardType = KeyboardType.Number
                        ),
                        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))


            // -----------------------
            // PRIVACY – switch
            // -----------------------
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Privacy: ${if (viewModel.privacy == "public") "Public" else "Private"}")
                Switch(
                    checked = viewModel.privacy == "public",
                    onCheckedChange = {
                        viewModel.privacy = if (it) "public" else "private"
                    }
                )
            }

            Spacer(Modifier.height(20.dp))


            // -----------------------
            // NOTES – optional
            // -----------------------
            OutlinedTextField(
                value = viewModel.notes,
                onValueChange = { viewModel.notes = it },
                label = { Text("Notes") },
                modifier = Modifier.fillMaxWidth(),
                maxLines = 4
            )

            Spacer(Modifier.height(30.dp))


            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = { viewModel.saveBookDetailsChanges() }
            ) {
                Text("Save")
            }
        }
    }


}