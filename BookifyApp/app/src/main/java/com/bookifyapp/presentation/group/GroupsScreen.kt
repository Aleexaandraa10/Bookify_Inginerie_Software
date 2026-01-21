package com.bookifyapp.presentation.group

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.bookifyapp.presentation.components.GroupItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupsScreen(
    onGroupClick: (Int, Int) -> Unit,
    onSearchClick: () -> Unit,
    onRequestsClick: (Int) -> Unit, //  Navigare spre Admin Panel
    viewModel: ChatViewModel = hiltViewModel(),
    seeAllGroupsOnMap: () -> Unit
) {
    val groups by viewModel.myGroups.collectAsState()
    val currentUserId = viewModel.currentUserId
    var showCreateDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Groups", style = MaterialTheme.typography.titleMedium) },
                windowInsets = WindowInsets(0.dp),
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
                FloatingActionButton(
                    onClick = { showCreateDialog = true },
                    containerColor = MaterialTheme.colorScheme.onPrimary,
                    contentColor = Color.White,
                    shape = CircleShape
                ) {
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
                            onAdminClick = { onRequestsClick(group.id) },
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 20.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clickable { seeAllGroupsOnMap() },
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                ),
                elevation = CardDefaults.cardElevation(4.dp)
            ){
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Row {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "See all groups on map",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Search groups on map")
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
            TextButton(onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) { Text("Cancel") }
        },
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RectangleShape
    )
}