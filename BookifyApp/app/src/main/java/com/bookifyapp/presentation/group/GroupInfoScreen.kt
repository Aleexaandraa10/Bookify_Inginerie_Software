package com.bookifyapp.presentation.group

import android.R
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.bookifyapp.data.dto.groups.GroupMemberDto
import androidx.compose.foundation.clickable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bookifyapp.presentation.ui.theme.BlackCherry
import com.bookifyapp.presentation.ui.theme.PowderBlush


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroupInfoScreen(
    groupId: Int,
    adminId: Int, // Primim Admin ID ca sa stim ce drepturi avem
    onBack: () -> Unit,
    onLeftGroup: () -> Unit,
    onMemberClick: (Int) -> Unit,
    onClickViewGroupOnMap: (Int, Boolean, Double?, Double?) -> Unit,
    viewModel: ChatViewModel = hiltViewModel(),
) {
    val members by viewModel.groupMembers.collectAsState()
    val currentUserId = viewModel.currentUserId

    val groupLocation by viewModel.groupLocation.collectAsState()

    val context = LocalContext.current

    val updateLocationMessage by viewModel.updateGroupLocationMessage.collectAsState()

    LaunchedEffect(groupId) {
        viewModel.loadGroupMembers(groupId)
    }

    LaunchedEffect(updateLocationMessage) {
        updateLocationMessage?.let { message ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit){
        viewModel.loadGroupLocation(groupId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = "Group Info",
                    style = MaterialTheme.typography.titleMedium)},
                windowInsets = WindowInsets(0.dp),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {


            Button(
                onClick = {
//                        viewModel.updateGroupLocation(
//                            groupId,
//                            currentUserId,
//                            45.4268,
//                            26.1025
//                        )
                    Log.d("GroupInfoScreen", "Ai apasta butonul")

                    if(groupLocation == null){
                        onClickViewGroupOnMap(groupId, currentUserId == adminId, null, null)
                        Log.d("GroupInfoScreen", "GroupLocation: null")
                    }
                    else{
                        onClickViewGroupOnMap(groupId, currentUserId == adminId, groupLocation?.latitude, groupLocation?.longitude)
                        Log.d("GroupInfoScreen", "GroupLocation: ${groupLocation?.latitude} si ${groupLocation?.longitude}")
                    }

                }
            ) {
                Text("See Group's Location")
            }


            Text(
                text = "Members (${members.size})",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(16.dp),
                color = MaterialTheme.colorScheme.onPrimary
            )

            // Lista Membri
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(members) { member ->
                    MemberItem(
                        member = member,
                        // Adminul vede butoanele de stergere
                        isAdminView = (currentUserId == adminId),
                        // Nu poti sa te stergi pe tine insuti
                        isSelf = (member.userId == currentUserId),
                        onClick = {
                            // dacă nu ești tu, mergi pe profilul lui
                            if (member.userId != currentUserId) {
                                onMemberClick(member.userId)
                            }
                        },
                        onKick = {
                            viewModel.removeMember(groupId, member.userId)
                        }
                    )
                }
            }

            // --- BUTON LEAVE GROUP ---
            // Afisam butonul DOAR daca userul curent NU este admin
            if (currentUserId != null && currentUserId != adminId) {
                Button(
                    onClick = {
                        viewModel.leaveGroup(groupId) {
                            onLeftGroup()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Icon(Icons.Default.ExitToApp, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Leave Group")
                }
            } else {
                // Mesaj pentru admin
                Text(
                    text = "You are the admin. You can't leave the group, but can delete it.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    modifier = Modifier.padding(16.dp).align(Alignment.CenterHorizontally)
                )

                Button(
                    onClick = {
                        viewModel.deleteGroup(groupId) { onLeftGroup() }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PowderBlush,
                        contentColor = BlackCherry
                    ),
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Delete Group")
                }
            }
        }
    }
}

@Composable
fun MemberItem(
    member: GroupMemberDto,
    isAdminView: Boolean,
    isSelf: Boolean,
    onClick: () -> Unit,
    onKick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .clickable(enabled = !isSelf) { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.onPrimary
        ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                // USERNAME (Daca exista, il afisam cu @, altfel fallback)
                val displayName = if (!member.username.isNullOrEmpty()) "@${member.username}" else "NoUsername"
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )

                if (isSelf) {
                    Text("(You)", style = MaterialTheme.typography.labelSmall, color = Color.Black)
                }
            }

            // Buton Kick (Doar pentru Admin, nu pe sine)
            if (isAdminView && !isSelf) {
                IconButton(onClick = onKick) {
                    Icon(Icons.Default.Delete, contentDescription = "Kick Member", tint = Color.Black)
                }
            }
        }
    }
}