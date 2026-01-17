package com.bookifyapp.presentation.auth

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.bookifyapp.presentation.Screen
import com.bookifyapp.presentation.ui.theme.BookifyScreen
import com.bookifyapp.presentation.components.Header

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    navController: NavHostController,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()

    var step by rememberSaveable { mutableIntStateOf(1) }

    var email by rememberSaveable { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordConfirmation by rememberSaveable { mutableStateOf("") }

    var age by rememberSaveable { mutableStateOf("") }
    var country by rememberSaveable { mutableStateOf("") }
    var bio by rememberSaveable { mutableStateOf("") }
    var photoUrl by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(state.success) {
        if (state.success) {
            Toast.makeText(context, "Registered successfully!", Toast.LENGTH_SHORT).show()
            navController.popBackStack()
        }
    }

    LaunchedEffect(state.error) {
        state.error?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            //Nu afisam in productie eroarea pr-zisa
//            Toast.makeText(context, "Error", Toast.LENGTH_SHORT).show()
        }
    }

    fun validateStep1(): Boolean {
        return when {
            email.isBlank() -> {
                Toast.makeText(context, "Email is required!", Toast.LENGTH_SHORT).show()
                false
            }
            username.isBlank() -> {
                Toast.makeText(context, "Username is required!", Toast.LENGTH_SHORT).show()
                false
            }
            password.isBlank() -> {
                Toast.makeText(context, "Password is required!", Toast.LENGTH_SHORT).show()
                false
            }
            password != passwordConfirmation -> {
                Toast.makeText(context, "Passwords do not match!", Toast.LENGTH_SHORT).show()
                false
            }
            else -> true
        }
    }

    val colors = MaterialTheme.colorScheme

    Column(modifier = Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.surface)
        .imePadding()
        .verticalScroll(rememberScrollState())
    ){

        Header()

            /* ---------- UI ROOT ---------- */
            BookifyScreen{ ui ->

                /* ---------- HEADER ---------- */
                Text(
                    text = "Sign Up",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.onPrimary
                )

                Spacer(Modifier.height(24.dp))

                if (step == 1) {

                    ui.TextField2(
                        value = email,
                        onValueChange = { email = it },
                        placeholder = "Email"
                    )

                    Spacer(Modifier.height(12.dp))

                    ui.TextField2(
                        value = username,
                        onValueChange = { username = it },
                        placeholder = "Username"
                    )

                    Spacer(Modifier.height(12.dp))

                    ui.TextField2(
                        value = password,
                        onValueChange = { password = it },
                        placeholder = "Password",
                        isPassword = true
                    )

                    Spacer(Modifier.height(12.dp))

                    ui.TextField2(
                        value = passwordConfirmation,
                        onValueChange = { passwordConfirmation = it },
                        placeholder = "Confirm password",
                        isPassword = true
                    )

                    Spacer(Modifier.height(24.dp))

                    Button(
                        enabled = !state.isLoading,
                        onClick = { if (validateStep1()) step = 2 },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "Next",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    Text(
                        text = "Go to Log in",
                        modifier = Modifier.clickable {
                            navController.navigate(Screen.Login.route)
                        }
                    )

                } else {

                    ui.TextField2(
                        value = age,
                        onValueChange = { age = it },
                        placeholder = "Age (optional)"
                    )

                    Spacer(Modifier.height(12.dp))

                    ui.TextField2(
                        value = country,
                        onValueChange = { country = it },
                        placeholder = "Country (optional)"
                    )

                    Spacer(Modifier.height(12.dp))

                    ui.TextField2(
                        value = bio,
                        onValueChange = { bio = it },
                        placeholder = "Bio (optional)"
                    )

                    Spacer(Modifier.height(12.dp))

                    ui.TextField2(
                        value = photoUrl,
                        onValueChange = { photoUrl = it },
                        placeholder = "Photo URL (optional)"
                    )

                    Spacer(Modifier.height(24.dp))

                    Row {
                        OutlinedButton(
                            enabled = !state.isLoading,
                            onClick = { step = 1 },
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 24.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Back")
                        }

                        Spacer(Modifier.width(12.dp))

                        Button(
                            enabled = !state.isLoading,
                            onClick = {
                                if (!validateStep1()) {
                                    step = 1
                                    return@Button
                                }
                                viewModel.register(
                                    email = email,
                                    password = password,
                                    username = username,
                                    age = age.toIntOrNull(),
                                    country = country.ifBlank { "" },
                                    bio = bio.ifBlank { "" },
                                    photoUrl = photoUrl.ifBlank { null }
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 24.dp),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = if (state.isLoading) "Registering..." else "Create account",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(30.dp))
            }

    }
}
