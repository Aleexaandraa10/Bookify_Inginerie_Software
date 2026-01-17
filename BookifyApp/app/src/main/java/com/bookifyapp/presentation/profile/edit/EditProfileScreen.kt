package com.bookifyapp.presentation.profile.edit

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.outlined.Done
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.bookifyapp.presentation.profile.ProfileViewModel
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
    val colors = MaterialTheme.colorScheme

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

        BookifyScreen(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp) // mai aerisit

        ) { components ->

            // HEADER – icon mai mic (consistent)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 16.dp)
                    .drawBehind {
                        val borderSize = .5.dp.toPx()
                        drawLine(
                            color = colors.onPrimary,
                            start = Offset(0f, size.height),
                            end = Offset(size.width, size.height),
                            strokeWidth = borderSize
                        )
                    }
                    .fillMaxWidth()
            ) {
                IconButton(
                    onClick = { navController.popBackStack() }
                ){
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBackIos,
                        contentDescription = "Back",
                        tint = colors.onPrimary
                    )
                }

                Spacer(Modifier.width(70.dp))

                Text(
                    text = "Edit profile",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onPrimary
                )


                Spacer(Modifier.width(90.dp))

                IconButton(
                    onClick = viewModel::saveChanges,
                ){
                    Icon(
                        imageVector = Icons.Outlined.Done,
                        contentDescription = "SaveChanges",
                        tint = colors.onPrimary
                    )
                }
            }




            Column{
                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Username",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onPrimary,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    textAlign = TextAlign.Start
                )
                Spacer(Modifier.height(6.dp))
                components.TextField2(
                    value = viewModel.username,
                    onValueChange = viewModel::onUsernameChange,
                    placeholder = "Username"
                )

                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Bio",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onPrimary,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    textAlign = TextAlign.Start
                )
                Spacer(Modifier.height(6.dp))
                components.TextField2(
                    value = viewModel.bio,
                    onValueChange = viewModel::onBioChange,
                    placeholder = "Bio"
                )

                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Country",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onPrimary,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    textAlign = TextAlign.Start
                )

                Spacer(Modifier.height(6.dp))
                components.TextField2(
                    value = viewModel.country,
                    onValueChange = viewModel::onCountryChange,
                    placeholder = "Country"
                )

                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Photo",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onPrimary,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                    textAlign = TextAlign.Start
                )

                Spacer(Modifier.height((6.dp)))
                components.TextField2(
                    value = viewModel.photoUrl,
                    onValueChange = viewModel::onPhotoUrlChange,
                    placeholder = "Photo URL"
                )

            }

        }
    }
}
