package com.bookifyapp.presentation.group

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Notifications // 🔔 Iconita Admin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.bookifyapp.domain.model.Group

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupsScreen(
    onGroupClick: (Int, Int) -> Unit,
    onSearchClick: () -> Unit,
    onRequestsClick: (Int) -> Unit, //  Navigare spre Admin Panel
    viewModel: ChatViewModel = hiltViewModel()
) {
    val groups by viewModel.myGroups.collectAsState()
    val currentUserId = viewModel.currentUserId
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Groups", style = MaterialTheme.typography.titleMedium) },
                actions = {
                    // Buton 1: Cautare
                    IconButton(onClick = { onSearchClick() }) {
                        Icon(Icons.Default.Search, contentDescription = "Search Groups")
                    }

                    //  Buton 2: REFRESH
                    IconButton(onClick = { viewModel.refreshGroups() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh List"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        floatingActionButton = {
            if (currentUserId != null) {
                FloatingActionButton(onClick = { showCreateDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Create group")
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (groups.isEmpty()) {
                Text(
                    text = "No groups yet",
                    modifier = Modifier.padding(16.dp),
                    color = Color.Gray
                )
            } else {
                LazyColumn {
                    items(groups) { group ->
                        GroupItem(
                            group = group,
                            currentUserId = currentUserId ?: 0,
                            onClick = { onGroupClick(group.id, group.adminId) },
                            onAdminClick = { onRequestsClick(group.id, ) },
                        )
                    }
                }
            }
        }

        if (showCreateDialog) {
            CreateGroupDialog(
                onDismiss = { showCreateDialog = false },
                onCreate = { name, topic ->
                    viewModel.createGroup(name, topic)
                    showCreateDialog = false
                }
            )
        }
    }
}

@Composable
fun GroupItem(
    group: Group,
    currentUserId: Int,
    onClick: () -> Unit,
    onAdminClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onClick() },
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = group.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "Topic: ${group.topic}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }

            // LOGICA DE ADMIN: Apare clopotelul doar daca esti Admin
            if (group.adminId == currentUserId) {
                IconButton(onClick = { onAdminClick() }) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Manage Requests",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}


@Composable
fun CreateGroupDialog(onDismiss: () -> Unit, onCreate: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Create a new group") },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Group name") })
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text("Topic") })
            }
        },
        confirmButton = {
            Button(onClick = {
                if (name.isNotEmpty()) onCreate(name, topic)
            }) {
                Text("Create")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}