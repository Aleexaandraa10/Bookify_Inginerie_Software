//package com.bookifyapp.presentation.main.profile.detailsBook
//
//import android.widget.Toast
//import androidx.compose.foundation.background
//import androidx.compose.foundation.clickable
//import androidx.compose.foundation.layout.Arrangement
//import androidx.compose.foundation.layout.Box
//import androidx.compose.foundation.layout.Column
//import androidx.compose.foundation.layout.Row
//import androidx.compose.foundation.layout.Spacer
//import androidx.compose.foundation.layout.fillMaxWidth
//import androidx.compose.foundation.layout.height
//import androidx.compose.foundation.layout.padding
//import androidx.compose.foundation.layout.size
//import androidx.compose.foundation.layout.width
//import androidx.compose.foundation.rememberScrollState
//import androidx.compose.foundation.text.KeyboardOptions
//import androidx.compose.foundation.verticalScroll
//import androidx.compose.material.icons.Icons
//import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
//import androidx.compose.material.icons.filled.Star
//import androidx.compose.material.icons.outlined.Done
//import androidx.compose.material3.Button
//import androidx.compose.material3.CenterAlignedTopAppBar
//import androidx.compose.material3.DropdownMenuItem
//import androidx.compose.material3.ExperimentalMaterial3Api
//import androidx.compose.material3.ExposedDropdownMenuBox
//import androidx.compose.material3.ExposedDropdownMenuDefaults
//import androidx.compose.material3.Icon
//import androidx.compose.material3.IconButton
//import androidx.compose.material3.LocalTextStyle
//import androidx.compose.material3.MaterialTheme
//import androidx.compose.material3.OutlinedTextField
//import androidx.compose.material3.Scaffold
//import androidx.compose.material3.Switch
//import androidx.compose.material3.Text
//import androidx.compose.runtime.Composable
//import androidx.compose.runtime.LaunchedEffect
//import androidx.compose.runtime.collectAsState
//import androidx.compose.runtime.getValue
//import androidx.compose.ui.Alignment
//import androidx.compose.ui.Modifier
//import androidx.compose.ui.draw.drawBehind
//import androidx.compose.ui.geometry.Offset
//import androidx.compose.ui.platform.LocalContext
//import androidx.compose.ui.text.input.KeyboardType
//import androidx.compose.ui.text.style.TextAlign
//import androidx.compose.ui.unit.dp
//import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
//import androidx.navigation.NavHostController
//import com.bookifyapp.presentation.main.profile.edit.components.BookifyDropdown
//import com.bookifyapp.presentation.components.Header
//
//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun BookDetailsScreen(
//    navController: NavHostController,
//    viewModel: BookDetailsViewModel = hiltViewModel(),
//) {
//
//
//    val state by viewModel.state.collectAsState()
//    val context = LocalContext.current
//    val colors = MaterialTheme.colorScheme
//
//    LaunchedEffect(Unit) {
//        viewModel.clearSuccessMessage()
//        viewModel.clearErrorMessage()
//    }
//
//    LaunchedEffect(state.successMessage) {
//        state.successMessage?.let {
//            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
//            viewModel.clearSuccessMessage()
//        }
//    }
//
//    LaunchedEffect(state.errorMessage) {
//        state.errorMessage?.let {
//            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
//            viewModel.clearErrorMessage()
//        }
//    }
//
//    Scaffold { padding ->
//
//        Column(
//            modifier = Modifier
//                .verticalScroll(rememberScrollState()),
//
//            horizontalAlignment = Alignment.CenterHorizontally
//        ) {
//            // -----------------------
//            // BOOK DETAILS HEADER
//            // -----------------------
//            Row(
//                verticalAlignment = Alignment.CenterVertically,
//                modifier = Modifier
//                    .drawBehind {
//                        val borderSize = .5.dp.toPx()
//                        drawLine(
//                            color = colors.onPrimary,
//                            start = Offset(0f, size.height),
//                            end = Offset(size.width, size.height),
//                            strokeWidth = borderSize
//                        )
//                    }
//                    .fillMaxWidth()
//            ) {
//                IconButton(
//                    onClick = { navController.popBackStack() }
//                ) {
//                    Icon(
//                        imageVector = Icons.AutoMirrored.Filled.ArrowBackIos,
//                        contentDescription = "Back",
//                        tint = colors.onPrimary
//                    )
//                }
//
//                Spacer(Modifier.width(80.dp))
//
//                Text(
//                    text = "Book details",
//                    style = MaterialTheme.typography.titleSmall,
//                    color = colors.onPrimary
//                )
//
//                Spacer(Modifier.width(90.dp))
//
//                IconButton(
//                    onClick = viewModel::saveBookDetailsChanges,
//                ) {
//                    Icon(
//                        imageVector = Icons.Outlined.Done,
//                        contentDescription = "SaveChanges",
//                        tint = colors.onPrimary
//                    )
//                }
//            }
//
//            Header()
//
//            // -----------------------
//            // TITLE + AUTHOR
//            // -----------------------
//            Text(
//                text = viewModel.title,
//                style = MaterialTheme.typography.bodyLarge,
//                modifier = Modifier.padding(horizontal = 24.dp)
//            )
//            Text(
//                text = "by ${viewModel.author}",
//                style = MaterialTheme.typography.bodySmall,
//                modifier = Modifier.padding(horizontal = 24.dp)
//            )
//            Spacer(Modifier.height(20.dp))
//
//
//            // linie despartitoare
//            Box(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(1.dp)
//                    .background(colors.onSurface.copy(alpha = 0.2f))
//            )
//
//            Spacer(Modifier.height(20.dp))
//            // -----------------------
//            // STATUS – dropdown
//            // -----------------------
//            val statuses = listOf("To read", "In Progress", "Read")
//            Row {
//                BookifyDropdown(
//                    options = statuses,
//                    selected = viewModel.status,
//                    onSelected = viewModel::onStatusChanged
//                )
//            }
//            Spacer(Modifier.height(20.dp))
//
//
//            // -----------------------
//            // RATING – slider
//            // -----------------------
//                Row (modifier = Modifier.padding(horizontal = 24.dp)) {
//                    for (i in 1..5) {
//                        Icon(
//                            imageVector = Icons.Filled.Star,
//                            contentDescription = "Star $i",
//                            tint = if (i <= viewModel.rating)
//                                MaterialTheme.colorScheme.onPrimary
//                            else
//                                MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
//
//                            modifier = Modifier
//                                .size(32.dp)
//                                .clickable {
//                                    viewModel.rating = i
//                                }
//                        )
//
//                        Spacer(Modifier.width(4.dp))
//                    }
//                }
//
//            Spacer(Modifier.height(20.dp))
//            Box(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .height(1.dp)
//                    .background(colors.onSurface.copy(alpha = 0.2f))
//            )
//            Spacer(Modifier.height(20.dp))
//
//            // -----------------------
//            // CURRENT PAGE – slider
//            // -----------------------
//            Column(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(horizontal = 24.dp)
//            ) {
//                Text(
//                    text = "Current Page",
//                    style = MaterialTheme.typography.bodyLarge
//                )
//
//                Spacer(Modifier.height(8.dp))
//
//                Row(
//                    verticalAlignment = Alignment.CenterVertically
//                ) {
//
//                    OutlinedTextField(
//                        value = viewModel.currentPage.toString(),
//                        onValueChange = { newText ->
//                            // acceptă doar cifre, ignoră ce nu e numeric
//                            val digits = newText.filter { it.isDigit() }
//                            if (digits.isNotEmpty()) {
//                                viewModel.currentPage = digits.toInt()
//                            }
//                        },
//                        modifier = Modifier.width(100.dp),
//                        singleLine = true,
//                        placeholder = { Text("Page") },
//                        keyboardOptions = KeyboardOptions.Default.copy(
//                            keyboardType = KeyboardType.Number
//                        ),
//                        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center)
//                    )
//                }
//            }
//
//            Spacer(Modifier.height(15.dp))
//
//
//            // -----------------------
//            // PRIVACY – switch
//            // -----------------------
//            Row(
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(horizontal = 24.dp),
//                horizontalArrangement = Arrangement.SpaceBetween,
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Text(
//                    text = "Privacy: ${if (viewModel.privacy == "public") "Public" else "Private"}",
//                    style = MaterialTheme.typography.bodyLarge
//                )
//                Switch(
//                    checked = viewModel.privacy == "public",
//                    onCheckedChange = {
//                        viewModel.privacy = if (it) "public" else "private"
//                    }
//                )
//            }
//
//            Spacer(Modifier.height(15.dp))
//
//
//            // -----------------------
//            // NOTES – optional
//            // -----------------------
//            OutlinedTextField(
//                value = viewModel.notes,
//                onValueChange = { viewModel.notes = it },
//                label = { Text("Notes") },
//                modifier = Modifier
//                    .fillMaxWidth()
//                    .padding(horizontal = 24.dp),
//                maxLines = 4
//            )
//
//            Spacer(Modifier.height(30.dp))
//        }
//    }
//}
package com.bookifyapp.presentation.main.profile.detailsBook

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Done
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import com.bookifyapp.presentation.components.Header
import com.bookifyapp.presentation.main.profile.edit.components.BookifyDropdown

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookDetailsScreen(
    navController: NavHostController,
    viewModel: BookDetailsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme

    val isEditing = viewModel.editMode
    val canSave = viewModel.hasUnsavedChanges()

    // culoare "read-only"
    val readOnlyColor = colors.onSurface.copy(alpha = 0.45f)
    val textColor = if (isEditing) colors.onSurface else readOnlyColor

    LaunchedEffect(Unit) {
        viewModel.clearSuccessMessage()
        viewModel.clearErrorMessage()
    }

    LaunchedEffect(state.successMessage) {
        state.successMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearSuccessMessage()
        }
    }

    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_LONG).show()
            viewModel.clearErrorMessage()
        }
    }

    Scaffold { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // -----------------------
            // HEADER
            // -----------------------
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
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
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBackIos,
                        contentDescription = "Back",
                        tint = colors.onPrimary
                    )
                }

                Spacer(Modifier.width(80.dp))

                Text(
                    text = "Book details",
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.onPrimary
                )

                Spacer(Modifier.weight(1f))

                // Cancel (X) doar în edit mode
                if (isEditing) {
                    IconButton(onClick = { viewModel.cancelEditing() }) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Cancel",
                            tint = colors.onPrimary
                        )
                    }
                }

                // Edit (pencil) când nu editezi / Save (done) când editezi
                IconButton(
                    onClick = {
                        if (!isEditing) {
                            viewModel.startEditing()
                        } else {
                            if (canSave) viewModel.saveBookDetailsChanges()
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (!isEditing) Icons.Filled.Edit else Icons.Outlined.Done,
                        contentDescription = if (!isEditing) "Edit" else "Save",
                        // dacă ești în edit mode dar n-ai modificări, îl “estompăm” un pic
                        tint = if (isEditing && !canSave) colors.onPrimary.copy(alpha = 0.5f)
                        else colors.onPrimary
                    )
                }
            }

            Header()

            // -----------------------
            // TITLE + AUTHOR
            // -----------------------
            Text(
                text = viewModel.title,
                style = MaterialTheme.typography.bodyLarge,
                color = textColor,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Text(
                text = "by ${viewModel.author}",
                style = MaterialTheme.typography.bodySmall,
                color = textColor,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            if (!isEditing) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Tap the pencil to edit",
                    style = MaterialTheme.typography.bodySmall,
                    color = readOnlyColor,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }

            Spacer(Modifier.height(20.dp))

            // separator
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colors.onSurface.copy(alpha = 0.2f))
            )

            Spacer(Modifier.height(20.dp))

            // -----------------------
            // STATUS – dropdown
            // -----------------------
            val statuses = listOf("To read", "In Progress", "Read")

            Row(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .alpha(if (isEditing) 1f else 0.6f)
            ) {
                BookifyDropdown(
                    options = statuses,
                    selected = viewModel.status,
                    onSelected = { selected ->
                        if (isEditing) viewModel.onStatusChanged(selected)
                    }
                )
            }

            Spacer(Modifier.height(20.dp))

            // -----------------------
            // RATING – stars
            // -----------------------
            Row(modifier = Modifier.padding(horizontal = 24.dp)) {
                for (i in 1..5) {
                    val filled = i <= viewModel.rating

                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Star $i",
                        tint = when {
                            filled && isEditing -> colors.onPrimary
                            filled && !isEditing -> colors.onPrimary.copy(alpha = 0.6f)
                            else -> colors.onSurface.copy(alpha = 0.3f)
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .clickable(enabled = isEditing) {
                                viewModel.rating = i
                            }
                    )

                    Spacer(Modifier.width(4.dp))
                }
            }

            Spacer(Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colors.onSurface.copy(alpha = 0.2f))
            )

            Spacer(Modifier.height(20.dp))

            // -----------------------
            // CURRENT PAGE
            // -----------------------
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
            ) {
                Text(
                    text = "Current Page",
                    style = MaterialTheme.typography.bodyLarge,
                    color = textColor
                )

                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = viewModel.currentPage.toString(),
                    onValueChange = { newText ->
                        if (!isEditing) return@OutlinedTextField
                        val digits = newText.filter { it.isDigit() }
                        viewModel.currentPage = digits.toIntOrNull() ?: 0
                    },
                    enabled = isEditing,
                    readOnly = !isEditing,
                    modifier = Modifier.width(100.dp),
                    singleLine = true,
                    placeholder = { Text("Page") },
                    keyboardOptions = KeyboardOptions.Default.copy(
                        keyboardType = KeyboardType.Number
                    ),
                    textStyle = LocalTextStyle.current.copy(
                        textAlign = TextAlign.Center,
                        color = if (isEditing) colors.onSurface else readOnlyColor
                    )
                )
            }

            Spacer(Modifier.height(15.dp))

            // -----------------------
            // PRIVACY – switch
            // -----------------------
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Privacy: ${if (viewModel.privacy == "public") "Public" else "Private"}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = textColor
                )
                Switch(
                    checked = viewModel.privacy == "public",
                    enabled = isEditing,
                    onCheckedChange = {
                        if (!isEditing) return@Switch
                        viewModel.privacy = if (it) "public" else "private"
                    }
                )
            }

            Spacer(Modifier.height(15.dp))

            // -----------------------
            // NOTES
            // -----------------------
            OutlinedTextField(
                value = viewModel.notes,
                onValueChange = { if (isEditing) viewModel.notes = it },
                label = { Text("Notes") },
                enabled = isEditing,
                readOnly = !isEditing,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                maxLines = 4,
                textStyle = LocalTextStyle.current.copy(
                    color = if (isEditing) colors.onSurface else readOnlyColor
                )
            )

            Spacer(Modifier.height(30.dp))
        }
    }
}
