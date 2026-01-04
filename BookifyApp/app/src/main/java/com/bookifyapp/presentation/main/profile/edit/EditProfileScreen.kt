package com.bookifyapp.presentation.main.profile.edit

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.bookifyapp.presentation.main.profile.ProfileViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navController: NavHostController,
    viewModel: EditProfileViewModel = hiltViewModel(),
    profileViewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(state.successMessage) {
        state.successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            profileViewModel.refreshProfile()
            navController.popBackStack()
        }
    }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text("Edit Profile") }) }
    ) { padding ->

        Column(
            modifier = Modifier.padding(padding).padding(16.dp)
        ) {
            OutlinedTextField(
                value = viewModel.username,
                onValueChange = viewModel::onUsernameChange,
                label = { Text("Username") }
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = viewModel.bio,
                onValueChange = viewModel::onBioChange,
                label = { Text("Bio") }
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = viewModel.country,
                onValueChange = viewModel::onCountryChange,
                label = { Text("Country") }
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = viewModel.photoUrl,
                onValueChange = viewModel::onPhotoUrlChange,
                label = { Text("Photo URL") }
            )

            Spacer(Modifier.height(20.dp))

            Button(
                modifier = Modifier.fillMaxWidth(),
                onClick = { viewModel.saveChanges() }
            ) {
                Text("Save")
            }
        }
    }
}
