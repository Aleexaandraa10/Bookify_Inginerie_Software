package com.bookifyapp.presentation.auth

import androidx.compose.foundation.clickable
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
import com.bookifyapp.presentation.Screen
import com.bookifyapp.presentation.navigation.Graph
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.LaunchedEffect
import android.widget.Toast
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel


//CAREFULL!!TopAppBar from Material3 IT'S NOT STABLE YET!!(or at least is not marked as stable)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(navController: NavHostController) {

    val context = LocalContext.current
    val viewModel: LoginViewModel = hiltViewModel()

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loginState by remember { mutableStateOf<String?>(null) }

    // Observăm starea ViewModel
    LaunchedEffect(Unit) {
        viewModel.state.collect { value ->
            loginState = value
        }
    }

    // Feedback către utilizator
    LaunchedEffect(loginState) {
        if (loginState == "success") {
            Toast.makeText(context, "Logged in successfully!", Toast.LENGTH_SHORT).show()
            navController.navigate(Graph.MAIN) {
                popUpTo(Graph.AUTH) { inclusive = true }
                launchSingleTop = true
            }
        } else if (loginState != null) {
            Toast.makeText(context, loginState, Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Login") },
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
                    value = username,
                    onValueChange = { username = it }
                )
                TextField(
                    label = { Text("Password") },
                    value = password,
                    onValueChange = { password = it },
                    visualTransformation = PasswordVisualTransformation()
                )
                Button(onClick = {
                    viewModel.login(username, password)
                }) {
                    Text("Login")
                }
                Text(
                    text = "Don't have an account?",
                    modifier = Modifier.clickable {
                        navController.navigate(Screen.Register.route)
                    }
                )
            }
        }
    }
}
