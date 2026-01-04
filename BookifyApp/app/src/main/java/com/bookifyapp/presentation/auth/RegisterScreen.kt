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
import androidx.compose.runtime.collectAsState
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(navController: NavHostController) {

    val context = LocalContext.current
    val viewModel: RegisterViewModel = hiltViewModel()
    val state by viewModel.state.collectAsState()

    // câmpuri din UI
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var country by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("") }
    var photoUrl by remember { mutableStateOf("") }

    var password by remember { mutableStateOf("") }
    var passwordConfirmation by remember { mutableStateOf("") }


    // dacă înregistrarea a reușit → navigăm înapoi
    LaunchedEffect(state.success) {
        if (state.success) {
            Toast.makeText(context, "Registered successfully!", Toast.LENGTH_SHORT).show()
            navController.popBackStack()
        }
    }

    // afișăm eroarea (dacă apare)
    LaunchedEffect(state.error) {
        state.error?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            //Nu afisam in productie eroarea pr-zisa
//            Toast.makeText(context, "Error", Toast.LENGTH_SHORT).show()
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
                    label = { Text("Username") },
                    value = username,
                    onValueChange = { username = it }
                )

                TextField(
                    label = { Text("Age") },
                    value = age,
                    onValueChange = { age = it }
                )

                TextField(
                    label = { Text("Country") },
                    value = country,
                    onValueChange = { country = it }
                )

                TextField(
                    label = { Text("Bio") },
                    value = bio,
                    onValueChange = { bio = it }
                )

                TextField(
                    label = { Text("Photo URL (optional)") },
                    value = photoUrl,
                    onValueChange = { photoUrl = it }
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


                Button(
                    enabled = !state.isLoading,
                    onClick = {
                        if (password != passwordConfirmation) {
                            Toast.makeText(context, "Passwords do not match!", Toast.LENGTH_SHORT).show()
                        } else if (username.isEmpty()) {
                            Toast.makeText(context, "Username is required!", Toast.LENGTH_SHORT).show()
                        } else {
                            viewModel.register(
                                email = email,
                                password = password,
                                username = username,
                                age = age.toIntOrNull(),
                                country = country,
                                bio = bio,
                                photoUrl = photoUrl.ifEmpty { null }
                            )
                        }
                    }
                ) {
                    Text(if (state.isLoading) "Registering..." else "Register")
                }
            }
        }
    }
}
