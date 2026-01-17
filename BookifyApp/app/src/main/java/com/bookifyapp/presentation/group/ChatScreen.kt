package com.bookifyapp.presentation.group

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.bookifyapp.domain.model.Message
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ChatScreen(
    groupId: Int,
    adminId: Int,
    onBack: () -> Unit,
    onInfoClick: (Int, Int) -> Unit,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val messages by viewModel.messages.collectAsState()
    val currentUserId = viewModel.currentUserId
    var textMessage by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    var scrollToBottom by remember { mutableStateOf(false) }
    var hasPerformedInitialScroll by remember { mutableStateOf(false) }

    LaunchedEffect(messages) {
        if (messages.isNotEmpty() && !hasPerformedInitialScroll) {
            listState.scrollToItem(messages.size - 1)
            hasPerformedInitialScroll = true
        }
    }
    // Refresh automat la 3 secunde
    LaunchedEffect(groupId) {
        while(true) {
            viewModel.loadMessages(groupId)
            delay(3000)
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = { Text("Chat", style = MaterialTheme.typography.titleMedium) },
                windowInsets = WindowInsets(0.dp),
                navigationIcon = {
                    IconButton(onClick = { onBack() }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                actions = {
                    IconButton(onClick = { onInfoClick(groupId, adminId) }) {
                        Icon(Icons.Default.Info, contentDescription = "Group Info")
                    }
                },
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = textMessage,
                    onValueChange = { textMessage = it },
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text(
                            "Write a message...",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    textStyle = MaterialTheme.typography.bodyMedium,
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        if (textMessage.isNotBlank() && currentUserId != null) {
                            viewModel.sendMessage(groupId, textMessage)
                            textMessage = ""
                        }
                    },
                    enabled = textMessage.isNotBlank()
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            reverseLayout = false
        ) {
            items(messages) { message ->
                val isMine = (currentUserId != null && message.userId == currentUserId)
                MessageBubble(
                    message = message,
                    isMyMessage = isMine,
                    onDelete = { msg ->
                        viewModel.deleteMessage(msg.id)
                    }
                )
            }
        }
    }
}

@Composable
fun MessageBubble(
    message: Message,
    isMyMessage: Boolean,
    onDelete: ((Message) -> Unit)? = null
) {
    var showPopup by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .combinedClickable(
                onClick = { /* nimic la click simplu */ },
                onLongClick = {
                    if (isMyMessage) showPopup = true
                }
            ),
        horizontalAlignment = if (isMyMessage) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = if (isMyMessage) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimary,
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (isMyMessage) 16.dp else 4.dp,
                bottomEnd = if (isMyMessage) 4.dp else 16.dp
            ),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                if (!isMyMessage) {
                    Text(
                        text = if (message.senderName.isNotEmpty()) "@${message.senderName}" else "NoUsername",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }

                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isMyMessage) MaterialTheme.colorScheme.onPrimary else Color.White,
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = formatMessageTime(message.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = if (isMyMessage) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.align(Alignment.End),
                    textAlign = TextAlign.End
                )
            }
        }

        if (showPopup) {
            DropdownMenu(
                expanded = showPopup,
                onDismissRequest = { showPopup = false },
                modifier = Modifier.height(60.dp),
                containerColor = MaterialTheme.colorScheme.onPrimary
            ) {
                DropdownMenuItem(
                    text = { Text("Delete", color = Color.White) }, // text alb
                    onClick = {
                        onDelete?.invoke(message)
                        showPopup = false
                    }
                )
            }
        }

    }
}




fun formatMessageTime(sentAt: String): String {
    return try {
        // 1. Definim formatul in care vine data de la server (ISO 8601)
        // Ex: "2024-02-15T14:30:00.000Z" sau similar
        val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        inputFormat.timeZone = TimeZone.getTimeZone("UTC") // Presupunem ca serverul trimite UTC

        val date = inputFormat.parse(sentAt)

        val outputFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        outputFormat.timeZone = TimeZone.getDefault()

        outputFormat.format(date ?: return sentAt)
    } catch (e: Exception) {
        sentAt
    }
}