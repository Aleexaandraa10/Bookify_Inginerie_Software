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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.bookifyapp.presentation.Screen
import com.bookifyapp.navigation.Graph
import com.bookifyapp.presentation.ui.theme.BookifyScreen
import com.bookifyapp.presentation.components.Header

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

    LaunchedEffect(Unit) {
        viewModel.state.collect { value ->
            loginState = value
        }
    }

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

    Column(modifier = Modifier
        .fillMaxSize()
        .background(MaterialTheme.colorScheme.surface)
        .imePadding()
        .verticalScroll(rememberScrollState())
    ){

        Header()

            /* ---------- CARD + CONTENT ---------- */
            BookifyScreen(
                modifier = Modifier.fillMaxSize()
            ) { ui ->

                Text(
                    text = "Welcome back!",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(Modifier.height(16.dp))

                ui.TextField2(
                    value = username,
                    onValueChange = { username = it },
                    placeholder = "Email"
                )

                Spacer(Modifier.height(12.dp))

                ui.TextField2(
                    value = password,
                    onValueChange = { password = it },
                    placeholder = "Password",
                    isPassword = true
                )

                Spacer(Modifier.height(24.dp))

                Button(
                    onClick = { viewModel.login(username, password) },
                    modifier = Modifier.fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Login")
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Go to Register",
                    modifier = Modifier.clickable {
                        navController.navigate(Screen.Register.route)
                    }
                )

        }
    }
}
