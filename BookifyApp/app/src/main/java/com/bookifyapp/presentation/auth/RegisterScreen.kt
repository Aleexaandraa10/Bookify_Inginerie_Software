package com.bookifyapp.presentation.auth

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.navigation.NavHostController
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import android.widget.Toast
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel


//CAREFULL!!TopAppBar from Material3 IT'S NOT STABLE YET!!(or at least is not marked as stable)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(navController: NavHostController) {

    val context = LocalContext.current
    val viewModel: RegisterViewModel = hiltViewModel()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordConfirmation by remember { mutableStateOf("") }

    // Starea ViewModel-ului
    var registerState by remember { mutableStateOf<String?>(null) }

    // Observăm Flow-ul manual
    LaunchedEffect(Unit) {
        viewModel.state.collect { value ->
            registerState = value
        }
    }

    // Reacționăm la starea în Compose
    LaunchedEffect(registerState) {
        if (registerState == "success") {
            Toast.makeText(context, "Registered successfully!", Toast.LENGTH_SHORT).show()
            navController.popBackStack()
        } else if (registerState != null) {
            Toast.makeText(context, registerState, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Register") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            Column {
                TextField(
                    label = { Text("Email") },
                    value = email,
                    onValueChange = { email = it }
                )
                TextField(
                    label = { Text("Password") },
                    value = password,
                    onValueChange = { password = it },
                    visualTransformation = PasswordVisualTransformation()
                )
                TextField(
                    label = { Text("Confirm password") },
                    value = passwordConfirmation,
                    onValueChange = { passwordConfirmation = it },
                    visualTransformation = PasswordVisualTransformation()
                )
                Button(onClick = {
                    if (password != passwordConfirmation) {
                        Toast.makeText(context, "Passwords do not match!", Toast.LENGTH_SHORT).show()
                    } else {
                        viewModel.register(email, password)
                    }
                }) {
                    Text("Register")
                }
            }
        }
    }
}
