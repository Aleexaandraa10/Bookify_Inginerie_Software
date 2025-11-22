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


//CAREFULL!!TopAppBar from Material3 IT'S NOT STABLE YET!!(or at least is not marked as stable)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(navController: NavHostController){

    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("")}

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {Text("Login")},
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) {innerPadding ->
        Box(
            modifier = Modifier.fillMaxWidth().padding(innerPadding),
            contentAlignment = Alignment.Center
        ){
            Column{
                TextField(
                    label = {Text("Username")},
                    value = username,
                    onValueChange = {username = it}
                )
                TextField(
                    label = {Text("Password")},
                    value = password,
                    onValueChange = {password = it},
                    visualTransformation = PasswordVisualTransformation()
                )
                Button(
                    onClick = { navController.navigate(Graph.MAIN){
                        popUpTo(Graph.AUTH){ inclusive = true }
                        //to avoid multiple instances of the same screen:
                        launchSingleTop = true
                    } }
                ){
                    Text("Login")
                }
                Text(
                    text = "Don't have an account?",
                    modifier = Modifier.clickable{
                        navController.navigate(Screen.Register.route)
                    }
                )

            }
        }
    }


}