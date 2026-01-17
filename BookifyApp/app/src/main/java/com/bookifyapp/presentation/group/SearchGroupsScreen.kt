package com.bookifyapp.presentation.group

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.material3.OutlinedTextFieldDefaults.contentPadding
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.bookifyapp.data.dto.groups.GroupSearchDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchGroupsScreen(
    onBack: () -> Unit,
    viewModel: ChatViewModel = hiltViewModel()
) {
    var searchQuery by remember { mutableStateOf("") }
    var searchResults by remember { mutableStateOf<List<GroupSearchDto>>(emptyList()) }
    val currentUserId = viewModel.currentUserId

    // Functie locala de cautare
    fun performSearch() {
        if (currentUserId != null && searchQuery.isNotBlank()) {
            viewModel.searchGroups(searchQuery) { results ->
                searchResults = results
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search...") },
                        textStyle = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(end = 8.dp)
                            .defaultMinSize(minHeight = 52.dp),
                        singleLine = true,
                        trailingIcon = {
                            IconButton(onClick = { performSearch() }) {
                                Icon(Icons.Default.Search, contentDescription = "Search")
                            }

                        }
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            items(searchResults) { group ->
                SearchGroupItem(
                    group = group,
                    onJoin = {
                        if (currentUserId != null) {
                            viewModel.joinGroup(group.groupId)
                            // Update local list visual logic (make it Pending)
                            searchResults = searchResults.map {
                                if (it.groupId == group.groupId) it.copy(requestStatus = "Pending") else it
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun SearchGroupItem(group: GroupSearchDto, onJoin: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth()
            .padding(vertical = 4.dp)
            .shadow(
                elevation = 16.dp,
                shape = RoundedCornerShape(50.dp),
                ambientColor = Color.Black.copy(alpha = 0.5f),
                spotColor = Color.Black.copy(alpha = 0.5f)
            ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = group.groupName, style = MaterialTheme.typography.titleSmall)
                Text(text = group.topic ?: "", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }

            if (group.requestStatus == "Pending") {
                Text("Pending", color = Color.Gray, style = MaterialTheme.typography.bodySmall)
            } else {
                Button(onClick = onJoin) {
                    Text("Join")
                }
            }
        }
    }
}
