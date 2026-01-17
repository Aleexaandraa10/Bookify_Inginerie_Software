package com.bookifyapp.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Subject
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.bookifyapp.presentation.ui.theme.BlackCherry

@Composable
fun BookItem(
    title: String?,
    coverUrl: String?,
    author: String? = null,
    canDelete: Boolean,
    onClick: () -> Unit = {},
    onSummaryClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {}
) {
    Column(modifier = Modifier.fillMaxWidth()) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            if (!coverUrl.isNullOrBlank()) {
                AsyncImage(
                    model = coverUrl,
                    contentDescription = title ?: "Cover",
                    modifier = Modifier
                        .size(width = 40.dp, height = 56.dp),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(width = 40.dp, height = 56.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable { onClick() }
            ) {
                Text(
                    text = title ?: "Unknown",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = author ?: "Unknown author",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            IconButton(onClick = onSummaryClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.Subject,
                    contentDescription = "Summary",
                    tint = BlackCherry,
                    modifier = Modifier.size(22.dp)
                )
            }

            if(canDelete) {
                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete")
                }
            }
        }

        HorizontalDivider(
            thickness = 0.6.dp,
            color = MaterialTheme.colorScheme.outlineVariant
        )
    }
}
