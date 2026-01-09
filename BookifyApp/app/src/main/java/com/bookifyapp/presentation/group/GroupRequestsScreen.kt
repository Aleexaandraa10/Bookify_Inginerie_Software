package com.bookifyapp.presentation.group

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

import com.bookifyapp.data.remote.dto.groups.GroupRequestDto

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupRequestsScreen(
    groupId: Int,
    onBack: () -> Unit,
    viewModel: ChatViewModel = hiltViewModel()
) {
    // 1. Luam lista de cereri din ViewModel
    val requests by viewModel.pendingRequests.collectAsState()

    // 2. Cand intram pe ecran, incarcam cererile pentru acest grup
    LaunchedEffect(groupId) {
        viewModel.loadGroupRequests(groupId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Requests") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { padding ->
        if (requests.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("There aren't pending requests", color = Color.Gray)
            }
        } else {
            LazyColumn(modifier = Modifier.padding(padding)) {
                items(requests) { request ->
                    RequestItem(
                        request = request,
                        onApprove = {
                            viewModel.handleRequest(request.requestId, true, groupId, request.userId)
                        },
                        onReject = {
                            viewModel.handleRequest(request.requestId, false, groupId, request.userId)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun RequestItem(
    request: GroupRequestDto,
    onApprove: () -> Unit,
    onReject: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant) // Culoare diferita putin
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = request.username, style = MaterialTheme.typography.titleMedium)
                Text(text = "Want to enter in your group", style = MaterialTheme.typography.bodySmall)
            }

            Row {
                // Buton REJECT (Rosu)
                IconButton(onClick = onReject) {
                    Icon(Icons.Default.Close, contentDescription = "Reject", tint = Color.Red)
                }
                // Buton APPROVE (Verde)
                IconButton(onClick = onApprove) {
                    Icon(Icons.Default.Check, contentDescription = "Approve", tint = Color(0xFF4CAF50))
                }
            }
        }
    }
}