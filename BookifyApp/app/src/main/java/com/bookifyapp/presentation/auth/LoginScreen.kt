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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.bookifyapp.presentation.ui.theme.BookifyScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    navController: NavHostController,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loginState by remember { mutableStateOf<String?>(null) }

    // Observăm ViewModel state
    LaunchedEffect(Unit) {
        viewModel.state.collect { value ->
            loginState = value
        }
    }

    // Feedback
    LaunchedEffect(loginState) {
        when (loginState) {
            "success" -> {
                Toast.makeText(context, "Logged in successfully!", Toast.LENGTH_SHORT).show()
                navController.navigate(Graph.MAIN) {
                    popUpTo(Graph.AUTH) { inclusive = true }
                    launchSingleTop = true
                }
            }
            null -> Unit
            else -> Toast.makeText(context, loginState, Toast.LENGTH_SHORT).show()
        }
    }

    // --- STRUCTURA UI --- //
    BookifyScreen { ui ->

        Text(
            text = "Welcome back!",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(Modifier.height(16.dp))

        ui.TextField(
            value = username,
            onValueChange = { username = it },
            label = "Email"
        )

        Spacer(Modifier.height(12.dp))

        ui.TextField(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            isPassword = true
        )

        Spacer(Modifier.height(24.dp))

        Button(onClick = { viewModel.login(username, password) }) {
            Text("Login")
        }

        Spacer(Modifier.height(16.dp))

        Text(
            text = "Don't have an account?",
            modifier = Modifier.clickable {
                navController.navigate(Screen.Register.route)
            }
        )
    }

}