//package com.bookifyapp.presentation.main.profile.edit
//
//import android.widget.Toast
//import androidx.compose.foundation.layout.*
//import androidx.compose.foundation.shape.RoundedCornerShape
//import androidx.compose.material3.*
//import androidx.compose.material3.HorizontalDivider
//import androidx.compose.runtime.*
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.unit.dp
//import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
//import androidx.navigation.NavHostController
//import com.bookifyapp.presentation.main.profile.ProfileViewModel
//import androidx.compose.ui.res.painterResource
//import com.bookifyapp.R
//
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun EditProfileScreen(
//    navController: NavHostController,
//    viewModel: EditProfileViewModel = hiltViewModel(),
//    profileViewModel: ProfileViewModel = hiltViewModel()
//) {
//    val state by viewModel.state.collectAsState()
//    val context = LocalContext.current
//
//    LaunchedEffect(state.successMessage) {
//        state.successMessage?.let {
//            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
//            profileViewModel.refreshProfile()
//            navController.popBackStack()
//        }
//    }
//
//    LaunchedEffect(state.errorMessage) {
//        state.errorMessage?.let {
//            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
//        }
//    }
//
//    Scaffold { padding ->
//
//        Box(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(padding),
//            contentAlignment = Alignment.Center
//        ) {
//
//            Card(
//                modifier = Modifier
//                    .fillMaxWidth(0.90f)
//                    .padding(top = 50.dp),
//                shape = RoundedCornerShape(26.dp),
//                elevation = CardDefaults.cardElevation(10.dp),
//                colors = CardDefaults.cardColors(
//                    containerColor = MaterialTheme.colorScheme.surface
//                )
//            ) {
//
//                Column(
//                    modifier = Modifier
//                        .padding(28.dp),
//                    horizontalAlignment = Alignment.CenterHorizontally,
//                    verticalArrangement = Arrangement.spacedBy(22.dp)
//                ) {
//                    Row(
//                        verticalAlignment = Alignment.CenterVertically,
//                        horizontalArrangement = Arrangement.spacedBy(12.dp)
//                    ) {
//                        Icon(
//                            painter = painterResource(id = R.drawable.edit),
//                            contentDescription = "Edit Icon",
//                            tint = MaterialTheme.colorScheme.primary,
//                            modifier = Modifier.size(28.dp)
//                        )
//
//                        Text(
//                            text = "Edit your profile",
//                            style = MaterialTheme.typography.headlineSmall,
//                            color = MaterialTheme.colorScheme.primary
//                        )
//                    }
//
//                    HorizontalDivider(
//                        thickness = 1.dp,
//                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
//                    )
//
//                    // USERNAME
//                    OutlinedTextField(
//                        value = viewModel.username,
//                        onValueChange = viewModel::onUsernameChange,
//                        label = { Text("Username") },
//                        modifier = Modifier.fillMaxWidth(),
//                        shape = RoundedCornerShape(14.dp)
//                    )
//
//                    // BIO
//                    OutlinedTextField(
//                        value = viewModel.bio,
//                        onValueChange = viewModel::onBioChange,
//                        label = { Text("Bio") },
//                        modifier = Modifier.fillMaxWidth(),
//                        shape = RoundedCornerShape(14.dp)
//                    )
//
//                    // COUNTRY
//                    OutlinedTextField(
//                        value = viewModel.country,
//                        onValueChange = viewModel::onCountryChange,
//                        label = { Text("Country") },
//                        modifier = Modifier.fillMaxWidth(),
//                        shape = RoundedCornerShape(14.dp)
//                    )
//
//                    // SAVE BUTTON
//                    Button(
//                        onClick = { viewModel.saveChanges() },
//                        modifier = Modifier
//                            .fillMaxWidth()
//                            .height(52.dp),
//                        shape = RoundedCornerShape(16.dp),
//                        colors = ButtonDefaults.buttonColors(
//                            containerColor = MaterialTheme.colorScheme.primary
//                        )
//                    ) {
//                        Text(
//                            "Save",
//                            color = MaterialTheme.colorScheme.onPrimary
//                        )
//                    }
//                }
//            }
//        }
//    }
//}
//
package com.bookifyapp.presentation.main.profile.edit

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.compose.ui.res.painterResource
import com.bookifyapp.R
import com.bookifyapp.presentation.main.profile.ProfileViewModel
import com.bookifyapp.presentation.ui.theme.BookifyScreen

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

    Scaffold { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentAlignment = Alignment.Center
        ) {

            BookifyScreen(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp), // mai aerisit
                centered = false
            ) { components ->

                // HEADER – icon mai mic (consistent)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.edit),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(36.dp) // FIX IMPORTANT
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Edit profile",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(Modifier.height(12.dp))

                components.TextField(
                    value = viewModel.username,
                    onValueChange = viewModel::onUsernameChange,
                    label = "Username"
                )

                Spacer(Modifier.height(16.dp))

                components.TextField(
                    value = viewModel.bio,
                    onValueChange = viewModel::onBioChange,
                    label = "Bio"
                )

                Spacer(Modifier.height(16.dp))

                components.TextField(
                    value = viewModel.country,
                    onValueChange = viewModel::onCountryChange,
                    label = "Country"
                )

                Spacer(Modifier.height(32.dp))

                // SAVE BUTTON – feedback vizual
                Button(
                    onClick = viewModel::saveChanges,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(18.dp),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 2.dp,
                        pressedElevation = 8.dp,
                        hoveredElevation = 6.dp
                    )
                ) {
                    Text("Save")
                }
            }
        }
    }
}
