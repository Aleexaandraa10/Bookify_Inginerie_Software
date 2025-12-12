package com.bookifyapp.presentation.ui.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.bookifyapp.R


@Composable
fun BookifyScreen(
    modifier: Modifier = Modifier,
    centered: Boolean = true,
    cardWidthFraction: Float = 0.88f,
    content: @Composable ColumnScope.(BookifyComponents) -> Unit
) {
    val components = BookifyComponents()
    val colors = MaterialTheme.colorScheme
    val bookifyComponents = GenericShape { size, _ ->
        moveTo(0f, 0f)
        lineTo(size.width, 0f)
        lineTo(size.width, size.height * 0.75f)

        quadraticTo(
            size.width * 0.75f,
            size.height * 0.95f,
            size.width * 0.5f,
            size.height * 0.85f
        )

        quadraticTo(
            size.width * 0.25f,
            size.height * 0.75f,
            0f,
            size.height * 0.9f
        )

        close()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {

        /* ---------- HEADER ROZ (FIGMA) ---------- */
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .height(320.dp)
                    .clip(bookifyComponents)
                    .background(
                        color = colors.primary
                    )
            ) {

                Image(
                    painter = painterResource(id = R.drawable.library),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
                        )
                )
            }

        }

        Card(
            modifier = Modifier.fillMaxWidth(cardWidthFraction),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {

            /* ---------- CONTENT ---------- */
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 25.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                content(components)
            }
        }
    }
}


class BookifyComponents {

    @Composable
    fun TextField(
        value: String,
        onValueChange: (String) -> Unit,
        label: String,
        isPassword: Boolean = false
    ) {
        TextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label, color = MaterialTheme.colorScheme.onPrimary) },

            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    12.dp,
                    RoundedCornerShape(14.dp),
                    ambientColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.30f),
                    spotColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.45f)
                )
                .border(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(14.dp)
                ),

            shape = RoundedCornerShape(14.dp),

            visualTransformation = if (isPassword)
                PasswordVisualTransformation()
            else
                VisualTransformation.None,

            colors = TextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                disabledContainerColor = MaterialTheme.colorScheme.surface,

                // scoatem liniile default
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,

                cursorColor = MaterialTheme.colorScheme.onPrimary,
            )
        )
    }
}
