package com.bookifyapp.presentation.main.profile.edit.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.bookifyapp.presentation.ui.theme.SoftBeige

//@Composable
//fun BookifyDropdown(
//    options: List<String>,
//    selected: String,
//    onSelected: (String) -> Unit
//) {
//    var expanded by remember { mutableStateOf(false) }
//
//    Box {
//        TextButton(onClick = { expanded = true }) {
//            Text("Filter ▼", color = MaterialTheme.colorScheme.primary)
//        }
//
//        DropdownMenu(
//            expanded = expanded,
//            onDismissRequest = { expanded = false },
//            shape = RoundedCornerShape(16.dp)
//        ) {
//            options.forEach { option ->
//
//                val isSelected = option == selected
//
//                val bgColor by animateColorAsState(
//                    if (isSelected)
//                        MaterialTheme.colorScheme.primary.copy(alpha = 0.20f)
//                    else
//                        Color.Transparent,
//                    label = "selectedBg"
//                )
//
//                DropdownMenuItem(
//                    text = {
//                        Text(
//                            text = option,
//                            fontWeight = if (isSelected)
//                                FontWeight.SemiBold
//                            else
//                                FontWeight.Normal
//                        )
//                    },
//                    onClick = {
//                        onSelected(option)
//                        expanded = false
//                    },
//                    modifier = Modifier
//                        .fillMaxWidth()
//                        .background(bgColor)
//                )
//            }
//        }
//    }
//}
@Composable
fun BookifyDropdown(
    options: List<String>,
    selected: String,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        TextButton(onClick = { expanded = true }) {
            Text("Filter ▼", color = MaterialTheme.colorScheme.primary)
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = RoundedCornerShape(18.dp),
            containerColor = SoftBeige,
            tonalElevation = 0.dp,
            shadowElevation = 10.dp
        ) {
            options.forEach { option ->

                val isSelected = option == selected
                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()

                val bgColor by animateColorAsState(
                    when {
                        isPressed ->
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                        isSelected ->
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                        else ->
                            Color.Transparent
                    },
                    label = "dropdownBg"
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .background(
                            color = bgColor,
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) {
                            onSelected(option)
                            expanded = false
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(
                        text = option,
                        fontWeight = if (isSelected)
                            FontWeight.SemiBold
                        else
                            FontWeight.Normal,
                        color = if (isSelected)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
